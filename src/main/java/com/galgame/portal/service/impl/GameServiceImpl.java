package com.galgame.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.galgame.portal.common.PageResponse;
import com.galgame.portal.entity.Favorite;
import com.galgame.portal.entity.Game;
import com.galgame.portal.entity.GameDetail;
import com.galgame.portal.exception.BusinessException;
import com.galgame.portal.mapper.FavoriteMapper;
import com.galgame.portal.mapper.GameDetailMapper;
import com.galgame.portal.mapper.GameMapper;
import com.galgame.portal.security.CurrentUser;
import com.galgame.portal.service.GameService;
import com.galgame.portal.vo.GameCardVO;
import com.galgame.portal.vo.GameDetailVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class GameServiceImpl implements GameService {

    private static final Logger log = LoggerFactory.getLogger(GameServiceImpl.class);
    private static final int ONLINE_STATUS = 1;
    private static final long MAX_PAGE_SIZE = 40;

    private final GameMapper gameMapper;
    private final GameDetailMapper gameDetailMapper;
    private final FavoriteMapper favoriteMapper;

    public GameServiceImpl(GameMapper gameMapper, GameDetailMapper gameDetailMapper, FavoriteMapper favoriteMapper) {
        this.gameMapper = gameMapper;
        this.gameDetailMapper = gameDetailMapper;
        this.favoriteMapper = favoriteMapper;
    }

    @Override
    public PageResponse<GameCardVO> pageGames(long pageNum, long pageSize, String keyword, Long categoryId, String sort) {
        long current = Math.max(pageNum, 1);
        long size = Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
        String trimmedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;

        log.debug(
                "Preparing game page query: current={}, size={}, keyword={}, categoryId={}, sort={}",
                current,
                size,
                trimmedKeyword,
                categoryId,
                sort
        );

        LambdaQueryWrapper<Game> wrapper = new LambdaQueryWrapper<Game>()
                .eq(Game::getStatus, ONLINE_STATUS)
                .eq(categoryId != null, Game::getCategoryId, categoryId);

        if (trimmedKeyword != null) {
            wrapper.and(query -> query
                    .like(Game::getTitle, trimmedKeyword)
                    .or()
                    .like(Game::getDescription, trimmedKeyword));
        }

        if ("download".equalsIgnoreCase(sort)) {
            wrapper.orderByDesc(Game::getDownloadCount).orderByDesc(Game::getCreatedAt);
        } else {
            wrapper.orderByDesc(Game::getCreatedAt).orderByDesc(Game::getDownloadCount);
        }

        Page<Game> page = gameMapper.selectPage(new Page<>(current, size), wrapper);
        List<GameCardVO> records = page.getRecords().stream()
                .map(this::toGameCard)
                .toList();

        log.info(
                "Game page query completed: current={}, size={}, total={}, pages={}, returned={}",
                page.getCurrent(),
                page.getSize(),
                page.getTotal(),
                page.getPages(),
                records.size()
        );
        return new PageResponse<>(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }

    private GameCardVO toGameCard(Game game) {
        return new GameCardVO(
                String.valueOf(game.getId()),
                game.getTitle(),
                game.getDescription(),
                game.getCoverUrl(),
                game.getDownloadUrl(),
                game.getDownloadCount(),
                String.valueOf(game.getCategoryId()),
                game.getCreatedAt()
        );
    }

    @Override
    public GameDetailVO detail(Long gameId) {
        Game game = gameMapper.selectOne(new LambdaQueryWrapper<Game>()
                .eq(Game::getId, gameId)
                .eq(Game::getStatus, ONLINE_STATUS)
                .last("LIMIT 1"));
        if (game == null) {
            throw new BusinessException(404, "game not found");
        }

        GameDetail detail = gameDetailMapper.selectOne(new LambdaQueryWrapper<GameDetail>()
                .eq(GameDetail::getGameId, gameId)
                .last("LIMIT 1"));
        boolean favorite = CurrentUser.optional()
                .map(user -> favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, user.userId())
                        .eq(Favorite::getGameId, gameId)) > 0)
                .orElse(false);

        return new GameDetailVO(
                String.valueOf(game.getId()),
                game.getTitle(),
                game.getDescription(),
                game.getCoverUrl(),
                game.getDownloadUrl(),
                game.getDownloadCount(),
                String.valueOf(game.getCategoryId()),
                detail == null ? generatedStory(game) : detail.getStoryIntro(),
                detail == null ? generatedRoute(game) : detail.getRouteIntro(),
                detail == null ? generatedCharacters(game) : detail.getCharacterIntro(),
                detail == null ? "Windows 10/11，4GB 内存，2GB 可用空间，支持键鼠操作。" : detail.getSystemRequirement(),
                detail == null ? "星屿同好会" : detail.getDeveloper(),
                detail == null ? null : detail.getReleaseDate(),
                detail == null ? "简体中文" : detail.getLanguage(),
                detail == null ? "2.4GB" : detail.getFileSize(),
                favorite,
                game.getCreatedAt()
        );
    }

    private String generatedStory(Game game) {
        return "《" + game.getTitle() + "》以“" + game.getDescription()
                + "”为开端，将玩家带入一段由选择、秘密与约定交织的视觉小说旅程。故事在日常与非日常之间缓慢展开，每一次对话都可能改变角色的距离，每一次分歧都指向不同的结局。";
    }

    private String generatedRoute(Game game) {
        return "本作包含主线剧情、角色个人线和隐藏回收要素。玩家可以通过关键词线索、好感选择和关键事件进入不同路线，体验从轻松日常到情绪爆发的完整叙事节奏。";
    }

    private String generatedCharacters(Game game) {
        return "角色设计强调“第一印象”和“路线反差”：看似熟悉的同伴会在个人线中揭开不为人知的心事，配角也会在关键节点推动真相与情感转折。";
    }
}
