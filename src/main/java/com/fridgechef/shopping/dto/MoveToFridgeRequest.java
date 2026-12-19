package com.fridgechef.shopping.dto;

import com.fridgechef.ingredient.StorageLocation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/** 체크한 장보기 항목들을 냉장고(식재료)로 옮기기 */
public record MoveToFridgeRequest(
        @NotEmpty(message = "냉장고에 넣을 항목을 선택해주세요.")
        @Size(max = 100, message = "한 번에 넣을 수 있는 항목이 너무 많아요.")
        List<@Valid @NotNull Item> items
) {

    public record Item(
            @NotNull(message = "항목을 선택해주세요.")
            Long id,

            @NotBlank(message = "재료 이름을 입력해주세요.")
            @Size(max = 50, message = "재료 이름은 50자 이하로 입력해주세요.")
            String name,

            @Size(max = 30, message = "수량은 30자 이하로 입력해주세요.")
            String quantity,

            @NotNull(message = "보관 위치를 선택해주세요.")
            StorageLocation storageLocation,

            @NotNull(message = "유통기한을 입력해주세요.")
            LocalDate expiryDate
    ) {
    }
}
