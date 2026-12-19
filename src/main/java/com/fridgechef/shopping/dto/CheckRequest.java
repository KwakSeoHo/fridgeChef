package com.fridgechef.shopping.dto;

import jakarta.validation.constraints.NotNull;

public record CheckRequest(
        @NotNull(message = "체크 여부를 보내주세요.")
        Boolean checked
) {
}
