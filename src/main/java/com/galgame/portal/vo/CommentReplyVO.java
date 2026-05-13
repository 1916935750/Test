package com.galgame.portal.vo;

import java.time.LocalDateTime;

public record CommentReplyVO(
        String id,
        String userId,
        String nickname,
        String content,
        String region,
        LocalDateTime createdAt
) {
}
