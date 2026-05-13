package com.galgame.portal.controller;

import com.galgame.portal.common.ApiResponse;
import com.galgame.portal.common.PageResponse;
import com.galgame.portal.service.GameInteractionService;
import com.galgame.portal.vo.DownloadRecordVO;
import com.galgame.portal.vo.FavoriteVO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final GameInteractionService gameInteractionService;

    public UserController(GameInteractionService gameInteractionService) {
        this.gameInteractionService = gameInteractionService;
    }

    @GetMapping("/favorites")
    public ApiResponse<PageResponse<FavoriteVO>> favorites(
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "20") @Min(1) @Max(40) long pageSize
    ) {
        return ApiResponse.ok(gameInteractionService.pageMyFavorites(pageNum, pageSize));
    }

    @GetMapping("/downloads")
    public ApiResponse<PageResponse<DownloadRecordVO>> downloads(
            @RequestParam(defaultValue = "1") @Min(1) long pageNum,
            @RequestParam(defaultValue = "20") @Min(1) @Max(40) long pageSize
    ) {
        return ApiResponse.ok(gameInteractionService.pageMyDownloads(pageNum, pageSize));
    }
}
