package com.fridgechef.ingredient.dto;

import com.fridgechef.ingredient.StorageLocation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record IngredientRequest(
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
