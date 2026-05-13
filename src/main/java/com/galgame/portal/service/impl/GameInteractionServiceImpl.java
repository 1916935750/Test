package com.galgame.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.galgame.portal.common.PageResponse;
import com.galgame.portal.entity.DownloadRecord;
import com.galgame.portal.entity.Favorite;
import com.galgame.portal.entity.Game;
import com.galgame.portal.exception.BusinessException;
import com.galgame.portal.mapper.DownloadRecordMapper;
import com.galgame.portal.mapper.FavoriteMapper;
import com.galgame.portal.mapper.GameMapper;
import com.galgame.portal.security.CurrentUser;
import com.galgame.portal.security.LoginUser;
import com.galgame.portal.service.GameInteractionService;
import com.galgame.portal.support.ClientIpResolver;
import com.galgame.portal.vo.DownloadRecordVO;
import com.galgame.portal.vo.DownloadResponse;
import com.galgame.portal.vo.FavoriteVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class GameInteractionServiceImpl implements GameInteractionService {

    private static final int ONLINE_STATUS = 1;
    private static final long MAX_PAGE_SIZE = 40;

    private final FavoriteMapper favoriteMapper;
    private final DownloadRecordMapper downloadRecordMapper;
    private final GameMapper gameMapper;
    private final ClientIpResolver clientIpResolver;

    public GameInteractionServiceImpl(
            FavoriteMapper favoriteMapper,
            DownloadRecordMapper downloadRecordMapper,
            GameMapper gameMapper,
            ClientIpResolver clientIpResolver
    ) {
        this.favoriteMapper = favoriteMapper;
        this.downloadRecordMapper = downloadRecordMapper;
        this.gameMapper = gameMapper;
        this.clientIpResolver = clientIpResolver;
    }

    @Override
    public void favorite(Long gameId) {
        LoginUser user = CurrentUser.required();
        ensureGameExists(gameId);

        Favorite favorite = new Favorite();
        favorite.setUserId(user.userId());
        favorite.setGameId(gameId);
        try {
            favoriteMapper.insert(favorite);
        } catch (DuplicateKeyException ignored) {
            // Idempotent favorite operation.
        }
    }

    @Override
    public void cancelFavorite(Long gameId) {
        LoginUser user = CurrentUser.required();
        favoriteMapper.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, user.userId())
                .eq(Favorite::getGameId, gameId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DownloadResponse download(Long gameId, HttpServletRequest request) {
        LoginUser user = CurrentUser.required();
        Game game = ensureGameExists(gameId);

        String ip = clientIpResolver.resolve(request);
        DownloadRecord record = new DownloadRecord();
        record.setUserId(user.userId());
        record.setGameId(gameId);
        record.setIpAddress(ip);
        record.setRegion(clientIpResolver.resolveRegion(ip));
        downloadRecordMapper.insert(record);

        gameMapper.update(null, new LambdaUpdateWrapper<Game>()
                .eq(Game::getId, gameId)
                .setSql("download_count = download_count + 1"));
        Game updated = gameMapper.selectById(gameId);
        return new DownloadResponse(game.getDownloadUrl(), updated.getDownloadCount());
    }

    @Override
    public PageResponse<FavoriteVO> pageMyFavorites(long pageNum, long pageSize) {
        LoginUser user = CurrentUser.required();
        Page<Favorite> page = favoriteMapper.selectPage(new Page<>(Math.max(pageNum, 1), normalizedSize(pageSize)),
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, user.userId())
                        .orderByDesc(Favorite::getCreatedAt));
        Map<Long, Game> games = gamesById(page.getRecords().stream().map(Favorite::getGameId).toList());
        List<FavoriteVO> records = page.getRecords().stream()
                .map(favorite -> {
                    Game game = games.get(favorite.getGameId());
                    return new FavoriteVO(
                            String.valueOf(favorite.getId()),
                            String.valueOf(favorite.getGameId()),
                            game == null ? "已下架游戏" : game.getTitle(),
                            game == null ? "" : game.getCoverUrl(),
                            game == null ? 0L : game.getDownloadCount(),
                            favorite.getCreatedAt()
                    );
                })
                .toList();
        return new PageResponse<>(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }

    @Override
    public PageResponse<DownloadRecordVO> pageMyDownloads(long pageNum, long pageSize) {
        LoginUser user = CurrentUser.required();
        Page<DownloadRecord> page = downloadRecordMapper.selectPage(new Page<>(Math.max(pageNum, 1), normalizedSize(pageSize)),
                new LambdaQueryWrapper<DownloadRecord>()
                        .eq(DownloadRecord::getUserId, user.userId())
                        .orderByDesc(DownloadRecord::getCreatedAt));
        Map<Long, Game> games = gamesById(page.getRecords().stream().map(DownloadRecord::getGameId).toList());
        List<DownloadRecordVO> records = page.getRecords().stream()
                .map(record -> {
                    Game game = games.get(record.getGameId());
                    return new DownloadRecordVO(
                            String.valueOf(record.getId()),
                            String.valueOf(record.getGameId()),
                            game == null ? "已下架游戏" : game.getTitle(),
                            record.getRegion(),
                            record.getCreatedAt()
                    );
                })
                .toList();
        return new PageResponse<>(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }

    private Game ensureGameExists(Long gameId) {
        Game game = gameMapper.selectOne(new LambdaQueryWrapper<Game>()
                .eq(Game::getId, gameId)
                .eq(Game::getStatus, ONLINE_STATUS)
                .last("LIMIT 1"));
        if (game == null) {
            throw new BusinessException(404, "game not found");
        }
        return game;
    }

    private long normalizedSize(long pageSize) {
        return Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
    }

    private Map<Long, Game> gamesById(List<Long> gameIds) {
        if (gameIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return gameMapper.selectBatchIds(gameIds).stream()
                .collect(Collectors.toMap(Game::getId, Function.identity()));
    }
}
