package com.fridgechef.common.constant;

/**
 * 장보기 목록 관련 기준값.
 */
public final class ShoppingPolicy {

    /** 회원 1명이 장보기 목록에 담을 수 있는 최대 항목 개수 */
    public static final int MAX_ITEMS_PER_MEMBER = 100;

    /** 항목 이름 최대 길이. 냉장고에 그대로 넣을 수 있도록 식재료 이름(50자)과 같게 맞춘다 */
    public static final int MAX_NAME_LENGTH = 50;

    /** 레시피에서 한 번에 담을 수 있는 재료 개수 */
    public static final int MAX_RECIPE_INGREDIENTS = 30;

    private ShoppingPolicy() {
    }
}
