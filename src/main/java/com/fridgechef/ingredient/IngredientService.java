package com.fridgechef.ingredient;

import com.fridgechef.common.constant.IngredientPolicy;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.ingredient.dto.IngredientRequest;
import com.fridgechef.ingredient.dto.IngredientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientMapper ingredientMapper;

    @Transactional(readOnly = true)
    public List<IngredientResponse> getActiveIngredients(Long memberId) {
        return ingredientMapper.findActiveByMemberId(memberId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IngredientResponse getIngredient(Long memberId, Long id) {
        return toResponse(findOwnedIngredient(memberId, id));
    }

    @Transactional
    public IngredientResponse create(Long memberId, IngredientRequest request) {
        if (ingredientMapper.countActiveByMemberId(memberId) >= IngredientPolicy.MAX_INGREDIENTS_PER_MEMBER) {
            throw new BusinessException(ErrorCode.INGREDIENT_LIMIT_EXCEEDED);
        }
        Ingredient ingredient = new Ingredient();
        ingredient.setMemberId(memberId);
        ingredient.setStatus(IngredientStatus.ACTIVE);
        applyRequest(ingredient, request);
        ingredientMapper.insert(ingredient);
        return toResponse(ingredient);
    }

    @Transactional
    public IngredientResponse update(Long memberId, Long id, IngredientRequest request) {
        Ingredient ingredient = findOwnedIngredient(memberId, id);
        applyRequest(ingredient, request);
        ingredientMapper.update(ingredient);
        return toResponse(ingredient);
    }

    @Transactional
    public void consume(Long memberId, Long id) {
        if (ingredientMapper.consume(id, memberId) == 0) {
            throw new BusinessException(ErrorCode.INGREDIENT_NOT_FOUND);
        }
    }

    @Transactional
    public void delete(Long memberId, Long id) {
        if (ingredientMapper.delete(id, memberId) == 0) {
            throw new BusinessException(ErrorCode.INGREDIENT_NOT_FOUND);
        }
    }

    private Ingredient findOwnedIngredient(Long memberId, Long id) {
        Ingredient ingredient = ingredientMapper.findByIdAndMemberId(id, memberId);
        if (ingredient == null) {
            throw new BusinessException(ErrorCode.INGREDIENT_NOT_FOUND);
        }
        return ingredient;
    }

    private void applyRequest(Ingredient ingredient, IngredientRequest request) {
        ingredient.setName(request.name().trim());
        ingredient.setQuantity(toNullIfBlank(request.quantity()));
        ingredient.setStorageLocation(request.storageLocation());
        ingredient.setExpiryDate(request.expiryDate());
    }

    private String toNullIfBlank(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }

    private IngredientResponse toResponse(Ingredient ingredient) {
        long daysLeft = calculateDaysLeft(ingredient.getExpiryDate());
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getQuantity(),
                ingredient.getStorageLocation(),
                ingredient.getStorageLocation().getLabel(),
                ingredient.getExpiryDate(),
                daysLeft,
                toDDayLabel(daysLeft),
                ExpiryStatus.from(daysLeft));
    }

    /**
     * 오늘 기준 유통기한까지 남은 일수. (유통기한이 오늘이면 0, 지났으면 음수)
     * 시간은 무시하고 날짜만 비교해서, 같은 날 안에서는 값이 바뀌지 않게 한다.
     */
    private long calculateDaysLeft(LocalDate expiryDate) {
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    /** 남은 일수를 "D-3", "D-Day", "만료" 같은 배지 문구로 바꾼다. */
    private String toDDayLabel(long daysLeft) {
        if (daysLeft < 0) {
            return "만료";
        }
        if (daysLeft == 0) {
            return "D-Day";
        }
        return "D-" + daysLeft;
    }
}
