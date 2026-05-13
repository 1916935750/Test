package com.galgame.portal.service;

import com.galgame.portal.common.PageResponse;
import com.galgame.portal.dto.CommentRequest;
import com.galgame.portal.vo.CommentVO;
import jakarta.servlet.http.HttpServletRequest;

public interface CommentService {

    PageResponse<CommentVO> pageComments(Long gameId, long pageNum, long pageSize);

    CommentVO comment(Long gameId, CommentRequest request, HttpServletRequest servletRequest);

    CommentVO reply(Long commentId, CommentRequest request, HttpServletRequest servletRequest);

    void like(Long commentId);

    void cancelLike(Long commentId);
}
