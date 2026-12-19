package com.fridgechef.shopping;

import com.fridgechef.common.constant.ShoppingPolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.ingredient.IngredientService;
import com.fridgechef.ingredient.dto.IngredientRequest;
import com.fridgechef.ingredient.dto.IngredientResponse;
import com.fridgechef.recipe.history.RecipeHistoryService;
import com.fridgechef.recipe.history.dto.SavedRecipeResponse;
import com.fridgechef.shopping.dto.MoveToFridgeRequest;
import com.fridgechef.shopping.dto.RecipeIngredientResponse;
import com.fridgechef.shopping.dto.RecipeShoppingRequest;
import com.fridgechef.shopping.dto.ShoppingItemRequest;
import com.fridgechef.shopping.dto.ShoppingItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ShoppingItemService {

    private final ShoppingItemMapper shoppingItemMapper;
    private final IngredientService ingredientService;
    private final RecipeHistoryService recipeHistoryService;

    @Transactional(readOnly = true)
    public List<ShoppingItemResponse> getItems(Long memberId) {
        return shoppingItemMapper.findByMemberId(memberId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public ShoppingItemResponse create(Long memberId, ShoppingItemRequest request) {
        checkLimit(memberId, 1);
        String name = request.name().trim();
        if (shoppingItemMapper.findUncheckedNames(memberId).contains(name)) {
            throw new BusinessException(ErrorCode.SHOPPING_ITEM_DUPLICATE);
        }
        ShoppingItem item = newItem(memberId, name, ShoppingSource.MANUAL, null);
        item.setQuantity(toNullIfBlank(request.quantity()));
        shoppingItemMapper.insert(item);
        return toResponse(shoppingItemMapper.findByIdAndMemberId(item.getId(), memberId));
    }

    /** 레시피 재료마다 냉장고에 있는지, 이미 장보기 목록에 있는지 표시해서 돌려준다. */
    @Transactional(readOnly = true)
    public List<RecipeIngredientResponse> getRecipeIngredients(Long memberId, Long recipeItemId) {
        SavedRecipeResponse recipe = recipeHistoryService.getRecipe(memberId, recipeItemId);
        List<String> fridgeNames = ingredientService.getActiveIngredients(memberId).stream()
                .map(IngredientResponse::name)
                .toList();
        Set<String> listNames = new HashSet<>(shoppingItemMapper.findUncheckedNames(memberId));
        return recipe.ingredients().stream()
                .map(text -> new RecipeIngredientResponse(
                        text, isInFridge(text, fridgeNames), listNames.contains(toItemName(text))))
                .toList();
    }

    /**
     * 레시피 재료 중 고른 것을 담는다. 이미 목록에 있는 재료는 건너뛰고, 실제로 담은 개수를 돌려준다.
     * 레시피에 없는 문장은 받지 않는다. (화면을 거치지 않은 임의 값 차단)
     */
    @Transactional
    public int addFromRecipe(Long memberId, RecipeShoppingRequest request) {
        SavedRecipeResponse recipe = recipeHistoryService.getRecipe(memberId, request.recipeItemId());
        Set<String> names = new HashSet<>(shoppingItemMapper.findUncheckedNames(memberId));
        List<String> toAdd = request.ingredients().stream()
                .filter(recipe.ingredients()::contains)
                .map(this::toItemName)
                .distinct()
                .filter(name -> !names.contains(name))
                .toList();
        checkLimit(memberId, toAdd.size());
        for (String name : toAdd) {
            shoppingItemMapper.insert(newItem(memberId, name, ShoppingSource.RECIPE, recipe.id()));
        }
        return toAdd.size();
    }

    @Transactional
    public void updateChecked(Long memberId, Long id, boolean checked) {
        if (shoppingItemMapper.updateChecked(id, memberId, checked ? 1 : 0) == 0) {
            throw new BusinessException(ErrorCode.SHOPPING_ITEM_NOT_FOUND);
        }
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        if (shoppingItemMapper.deleteByIdAndMemberId(id, memberId) == 0) {
            throw new BusinessException(ErrorCode.SHOPPING_ITEM_NOT_FOUND);
        }
    }

    @Transactional
    public int deleteChecked(Long memberId) {
        return shoppingItemMapper.deleteChecked(memberId);
    }

    /**
     * 고른 항목을 식재료로 등록하고 장보기 목록에서 지운다.
     * 한 트랜잭션이라 하나라도 실패하면(재료 개수 초과 등) 아무것도 바뀌지 않는다.
     */
    @Transactional
    public int moveToFridge(Long memberId, MoveToFridgeRequest request) {
        for (MoveToFridgeRequest.Item item : request.items()) {
            delete(memberId, item.id());
            ingredientService.create(memberId, new IngredientRequest(
                    item.name(), item.quantity(), item.storageLocation(), item.expiryDate()));
        }
        return request.items().size();
    }

    private void checkLimit(Long memberId, int addCount) {
        if (shoppingItemMapper.countByMemberId(memberId) + addCount > ShoppingPolicy.MAX_ITEMS_PER_MEMBER) {
            throw new BusinessException(ErrorCode.SHOPPING_LIMIT_EXCEEDED);
        }
    }

    /**
     * 레시피 재료는 "계란 2개"처럼 이름과 양이 한 문장이라 정확히 비교할 수 없다.
     * 냉장고 재료 이름이 문장 안에 들어 있으면 "있음"으로 보고, 최종 선택은 사용자가 체크로 한다.
     */
    private boolean isInFridge(String text, List<String> fridgeNames) {
        return fridgeNames.stream().anyMatch(text::contains);
    }

    /** 레시피 문장을 그대로 항목 이름으로 쓴다. 냉장고에 옮길 수 있게 식재료 이름 길이에 맞춰 자른다. */
    private String toItemName(String text) {
        String name = text.trim();
        return name.length() > ShoppingPolicy.MAX_NAME_LENGTH
                ? name.substring(0, ShoppingPolicy.MAX_NAME_LENGTH)
                : name;
    }

    private ShoppingItem newItem(Long memberId, String name, ShoppingSource source, Long recipeItemId) {
        ShoppingItem item = new ShoppingItem();
        item.setMemberId(memberId);
        item.setName(name);
        item.setSource(source);
        item.setRecipeItemId(recipeItemId);
        return item;
    }

    private String toNullIfBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private ShoppingItemResponse toResponse(ShoppingItem item) {
        return new ShoppingItemResponse(item.getId(), item.getName(), item.getQuantity(),
                item.isChecked(), item.getSource(), item.getRecipeName());
    }
}
