package com.galgame.portal.vo;

import java.time.LocalDateTime;

public record GameCardVO(
        String id,
        String title,
        String description,
        String coverUrl,
        String downloadUrl,
        Long downloadCount,
        String categoryId,
        LocalDateTime createdAt
) {
}
