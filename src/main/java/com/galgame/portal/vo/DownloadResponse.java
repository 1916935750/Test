package com.galgame.portal.vo;

public record DownloadResponse(
        String downloadUrl,
        Long downloadCount
) {
}
