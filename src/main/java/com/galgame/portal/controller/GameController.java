package com.galgame.portal.controller;

import com.galgame.portal.common.ApiResponse;
import com.galgame.portal.common.PageResponse;
import com.galgame.portal.dto.CommentRequest;
import com.galgame.portal.service.CommentService;
import com.galgame.portal.service.GameInteractionService;
import com.galgame.portal.service.GameService;
import com.galgame.portal.vo.CommentVO;
import com.galgame.portal.vo.DownloadResponse;
import com.galgame.portal.vo.GameCardVO;
import com.galgame.portal.vo.GameDetailVO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/games")
public class GameController {

    private static final Logger log = LoggerFactory.getLogger(GameController.class);

    private final GameService gameService;
    private final GameInteractionService gameInteractionService;
    private final CommentService commentService;

    public GameController(GameService gameService, GameInteractionService gameInteractionService, CommentService commentService) {
        this.gameService = gameService;
        this.gameInteractionService = gameInteractionService;
        this.commentService = commentService;
    }

    @GetMapping("/page")
    public ApiResponse<PageResponse<GameCardVO>> pageGames(
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "12") @Min(1) @Max(40) long pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "latest") String sort
    ) {
        log.info(
                "Received game page request: pageNum={}, pageSize={}, keyword={}, categoryId={}, sort={}",
                pageNum,
                pageSize,
                keyword,
                categoryId,
                sort
        );
        return ApiResponse.ok(gameService.pageGames(pageNum, pageSize, keyword, categoryId, sort));
    }

    @GetMapping("/{gameId}")
    public ApiResponse<GameDetailVO> detail(@PathVariable Long gameId) {
        return ApiResponse.ok(gameService.detail(gameId));
    }

    @PostMapping("/{gameId}/favorite")
    public ApiResponse<Void> favorite(@PathVariable Long gameId) {
        gameInteractionService.favorite(gameId);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{gameId}/favorite")
    public ApiResponse<Void> cancelFavorite(@PathVariable Long gameId) {
        gameInteractionService.cancelFavorite(gameId);
        return ApiResponse.ok();
    }

    @PostMapping("/{gameId}/download")
    public ApiResponse<DownloadResponse> download(@PathVariable Long gameId, HttpServletRequest request) {
        return ApiResponse.ok(gameInteractionService.download(gameId, request));
    }

    @GetMapping("/{gameId}/comments")
    public ApiResponse<PageResponse<CommentVO>> comments(
            @PathVariable Long gameId,
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) long pageSize
    ) {
        return ApiResponse.ok(commentService.pageComments(gameId, pageNum, pageSize));
    }

    @PostMapping("/{gameId}/comments")
    public ApiResponse<CommentVO> comment(
            @PathVariable Long gameId,
            @Valid @RequestBody CommentRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(commentService.comment(gameId, request, servletRequest));
    }
}
