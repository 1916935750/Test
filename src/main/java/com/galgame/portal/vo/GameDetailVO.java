package com.galgame.portal.vo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GameDetailVO(
        String id,
        String title,
        String description,
        String coverUrl,
        String downloadUrl,
        Long downloadCount,
        String categoryId,
        String storyIntro,
        String routeIntro,
        String characterIntro,
        String systemRequirement,
        String developer,
        LocalDate releaseDate,
        String language,
        String fileSize,
        boolean favorite,
        LocalDateTime createdAt
) {
}
