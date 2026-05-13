package com.galgame.portal.service;

import com.galgame.portal.common.PageResponse;
import com.galgame.portal.vo.DownloadRecordVO;
import com.galgame.portal.vo.DownloadResponse;
import com.galgame.portal.vo.FavoriteVO;
import jakarta.servlet.http.HttpServletRequest;

public interface GameInteractionService {

    void favorite(Long gameId);

    void cancelFavorite(Long gameId);

    DownloadResponse download(Long gameId, HttpServletRequest request);

    PageResponse<FavoriteVO> pageMyFavorites(long pageNum, long pageSize);

    PageResponse<DownloadRecordVO> pageMyDownloads(long pageNum, long pageSize);
}
