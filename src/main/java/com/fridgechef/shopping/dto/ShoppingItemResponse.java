package com.fridgechef.shopping.dto;

import com.fridgechef.shopping.ShoppingSource;

/**
 * 화면에 보여줄 장보기 항목. recipeName은 레시피에서 담은 항목일 때만 값이 있다.
 */
public record ShoppingItemResponse(
        Long id,
        String name,
        String quantity,
        boolean checked,
        ShoppingSource source,
        String recipeName
) {
}
