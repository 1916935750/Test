package com.galgame.portal.vo;

import java.time.LocalDateTime;
import java.util.List;

public record CommentVO(
        String id,
        String userId,
        String nickname,
        String content,
        Integer likeCount,
        boolean liked,
        String region,
        LocalDateTime createdAt,
        List<CommentReplyVO> replies
) {
}
