package com.galgame.portal.vo;

import java.time.LocalDateTime;

public record FavoriteVO(
        String id,
        String gameId,
        String title,
        String coverUrl,
        Long downloadCount,
        LocalDateTime createdAt
) {
}
