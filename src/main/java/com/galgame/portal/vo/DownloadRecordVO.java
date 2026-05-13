package com.galgame.portal.vo;

import java.time.LocalDateTime;

public record DownloadRecordVO(
        String id,
        String gameId,
        String title,
        String region,
        LocalDateTime createdAt
) {
}
