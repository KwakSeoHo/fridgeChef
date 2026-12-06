package com.fridgechef.ingredient;

public enum StorageLocation {
    FRIDGE("냉장"),
    FREEZER("냉동"),
    ROOM("실온");

    private final String label;

    StorageLocation(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
