package com.fridgechef.recipe.history.dto;

import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(
        @NotNull(message = "즐겨찾기 여부를 보내주세요.")
        Boolean favorite
) {
}
