package com.galgame.portal.common;

import java.util.List;

public record PageResponse<T>(
        List<T> records,
        long total,
        long current,
        long size,
        long pages
) {
}
