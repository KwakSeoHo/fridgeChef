package com.fridgechef.ingredient;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * INGREDIENT 테이블 매핑 객체(VO). Controller나 JSP에 직접 노출하지 않는다.
 */
@Getter
@Setter
public class Ingredient {
    private Long id;
    private Long memberId;
    private String name;
    private String quantity;
    private StorageLocation storageLocation;
    private LocalDate expiryDate;
    private IngredientStatus status;
    private LocalDateTime consumedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
