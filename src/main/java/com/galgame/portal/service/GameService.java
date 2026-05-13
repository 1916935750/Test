package com.galgame.portal.service;

import com.galgame.portal.common.PageResponse;
import com.galgame.portal.vo.GameCardVO;
import com.galgame.portal.vo.GameDetailVO;

public interface GameService {

    PageResponse<GameCardVO> pageGames(long pageNum, long pageSize, String keyword, Long categoryId, String sort);

    GameDetailVO detail(Long gameId);
}
