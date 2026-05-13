package com.galgame.portal.controller;

import com.galgame.portal.common.ApiResponse;
import com.galgame.portal.dto.CommentRequest;
import com.galgame.portal.service.CommentService;
import com.galgame.portal.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/{commentId}/replies")
    public ApiResponse<CommentVO> reply(
            @PathVariable Long commentId,
            @Valid @RequestBody CommentRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(commentService.reply(commentId, request, servletRequest));
    }

    @PostMapping("/{commentId}/like")
    public ApiResponse<Void> like(@PathVariable Long commentId) {
        commentService.like(commentId);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{commentId}/like")
    public ApiResponse<Void> cancelLike(@PathVariable Long commentId) {
        commentService.cancelLike(commentId);
        return ApiResponse.ok();
    }
}
