package com.fridgechef.shopping.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 장보기 목록에 직접 추가 */
public record ShoppingItemRequest(
        @NotBlank(message = "재료 이름을 입력해주세요.")
        @Size(max = 50, message = "재료 이름은 50자 이하로 입력해주세요.")
        String name,

        @Size(max = 30, message = "수량은 30자 이하로 입력해주세요.")
        String quantity
) {
}
