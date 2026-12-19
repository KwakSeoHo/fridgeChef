package com.fridgechef.shopping;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * SHOPPING_ITEM 테이블 매핑 객체(VO). Controller나 JSP에 직접 노출하지 않는다.
 */
@Getter
@Setter
public class ShoppingItem {
    private Long id;
    private Long memberId;
    private String name;
    private String quantity;
    private boolean checked;
    private ShoppingSource source;
    private Long recipeItemId;
    /** 조회할 때만 채워진다. 레시피에서 담은 항목의 레시피 이름 */
    private String recipeName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
