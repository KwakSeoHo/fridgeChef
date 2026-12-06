package com.fridgechef.ingredient.dto;

import com.fridgechef.ingredient.ExpiryStatus;
import com.fridgechef.ingredient.StorageLocation;

import java.time.LocalDate;

/**
 * 화면에 보여줄 식재료 정보. D-Day 계산 결과(daysLeft, dDayLabel, expiryStatus)를 함께 담는다.
 */
public record IngredientResponse(
        Long id,
        String name,
        String quantity,
        StorageLocation storageLocation,
        String storageLabel,
        LocalDate expiryDate,
        long daysLeft,
        String dDayLabel,
        ExpiryStatus expiryStatus
) {
}
