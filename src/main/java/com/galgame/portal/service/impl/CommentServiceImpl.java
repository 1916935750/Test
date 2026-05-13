package com.galgame.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.galgame.portal.common.PageResponse;
import com.galgame.portal.dto.CommentRequest;
import com.galgame.portal.entity.Comment;
import com.galgame.portal.entity.CommentLike;
import com.galgame.portal.entity.Game;
import com.galgame.portal.entity.User;
import com.galgame.portal.exception.BusinessException;
import com.galgame.portal.mapper.CommentLikeMapper;
import com.galgame.portal.mapper.CommentMapper;
import com.galgame.portal.mapper.GameMapper;
import com.galgame.portal.mapper.UserMapper;
import com.galgame.portal.security.CurrentUser;
import com.galgame.portal.security.LoginUser;
import com.galgame.portal.service.CommentService;
import com.galgame.portal.support.ClientIpResolver;
import com.galgame.portal.vo.CommentReplyVO;
import com.galgame.portal.vo.CommentVO;
import com.galgame.portal.websocket.CommentWebSocketHandler;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
public class CommentServiceImpl implements CommentService {

    private static final int NORMAL_STATUS = 1;
    private static final long MAX_PAGE_SIZE = 50;

    private final CommentMapper commentMapper;
    private final CommentLikeMapper commentLikeMapper;
    private final GameMapper gameMapper;
    private final UserMapper userMapper;
    private final ClientIpResolver clientIpResolver;
    private final CommentWebSocketHandler webSocketHandler;

    public CommentServiceImpl(
            CommentMapper commentMapper,
            CommentLikeMapper commentLikeMapper,
            GameMapper gameMapper,
            UserMapper userMapper,
            ClientIpResolver clientIpResolver,
            CommentWebSocketHandler webSocketHandler
    ) {
        this.commentMapper = commentMapper;
        this.commentLikeMapper = commentLikeMapper;
        this.gameMapper = gameMapper;
        this.userMapper = userMapper;
        this.clientIpResolver = clientIpResolver;
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public PageResponse<CommentVO> pageComments(Long gameId, long pageNum, long pageSize) {
        Page<Comment> page = commentMapper.selectPage(new Page<>(Math.max(pageNum, 1), normalizedSize(pageSize)),
                new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getGameId, gameId)
                        .isNull(Comment::getParentId)
                        .eq(Comment::getStatus, NORMAL_STATUS)
                        .orderByDesc(Comment::getCreatedAt));
        List<Long> parentIds = page.getRecords().stream().map(Comment::getId).toList();
        List<Comment> replies = parentIds.isEmpty()
                ? List.of()
                : commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                        .in(Comment::getParentId, parentIds)
                        .eq(Comment::getStatus, NORMAL_STATUS)
                        .orderByAsc(Comment::getCreatedAt));
        Map<Long, List<Comment>> repliesByParent = replies.stream()
                .collect(Collectors.groupingBy(Comment::getParentId));
        Map<Long, User> users = usersById(Stream.concat(page.getRecords().stream(), replies.stream())
                .map(Comment::getUserId)
                .collect(Collectors.toSet()));
        Set<Long> likedIds = likedCommentIds(Stream.concat(page.getRecords().stream(), replies.stream())
                .map(Comment::getId)
                .collect(Collectors.toSet()));

        List<CommentVO> records = page.getRecords().stream()
                .map(comment -> toCommentVO(comment, repliesByParent.getOrDefault(comment.getId(), List.of()), users, likedIds))
                .toList();
        return new PageResponse<>(records, page.getTotal(), page.getCurrent(), page.getSize(), page.getPages());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO comment(Long gameId, CommentRequest request, HttpServletRequest servletRequest) {
        ensureGameExists(gameId);
        Comment comment = buildComment(gameId, null, request, servletRequest);
        commentMapper.insert(comment);
        webSocketHandler.broadcast(gameId, "comment.created", comment.getId());
        return toCommentVO(comment, List.of(), usersById(Set.of(comment.getUserId())), Set.of());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO reply(Long commentId, CommentRequest request, HttpServletRequest servletRequest) {
        Comment parent = commentMapper.selectOne(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getId, commentId)
                .isNull(Comment::getParentId)
                .eq(Comment::getStatus, NORMAL_STATUS)
                .last("LIMIT 1"));
        if (parent == null) {
            throw new BusinessException(404, "comment not found");
        }
        Comment reply = buildComment(parent.getGameId(), parent.getId(), request, servletRequest);
        commentMapper.insert(reply);
        webSocketHandler.broadcast(parent.getGameId(), "comment.replied", reply.getId());
        Set<Long> userIds = Stream.of(parent.getUserId(), reply.getUserId()).collect(Collectors.toSet());
        return toCommentVO(parent, List.of(reply), usersById(userIds), Set.of());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long commentId) {
        LoginUser user = CurrentUser.required();
        Comment comment = ensureCommentExists(commentId);
        CommentLike like = new CommentLike();
        like.setCommentId(commentId);
        like.setUserId(user.userId());
        try {
            commentLikeMapper.insert(like);
            commentMapper.update(null, new LambdaUpdateWrapper<Comment>()
                    .eq(Comment::getId, commentId)
                    .setSql("like_count = like_count + 1"));
            webSocketHandler.broadcast(comment.getGameId(), "comment.liked", commentId);
        } catch (DuplicateKeyException ignored) {
            // Idempotent like operation.
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelLike(Long commentId) {
        LoginUser user = CurrentUser.required();
        Comment comment = ensureCommentExists(commentId);
        int deleted = commentLikeMapper.delete(new LambdaQueryWrapper<CommentLike>()
                .eq(CommentLike::getCommentId, commentId)
                .eq(CommentLike::getUserId, user.userId()));
        if (deleted > 0) {
            commentMapper.update(null, new LambdaUpdateWrapper<Comment>()
                    .eq(Comment::getId, commentId)
                    .gt(Comment::getLikeCount, 0)
                    .setSql("like_count = like_count - 1"));
            webSocketHandler.broadcast(comment.getGameId(), "comment.unliked", commentId);
        }
    }

    private Comment buildComment(Long gameId, Long parentId, CommentRequest request, HttpServletRequest servletRequest) {
        LoginUser user = CurrentUser.required();
        String content = request.content().trim();
        if (!StringUtils.hasText(content)) {
            throw new BusinessException("comment content cannot be empty");
        }
        String ip = clientIpResolver.resolve(servletRequest);
        Comment comment = new Comment();
        comment.setGameId(gameId);
        comment.setUserId(user.userId());
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setLikeCount(0);
        comment.setIpAddress(ip);
        comment.setRegion(clientIpResolver.resolveRegion(ip));
        comment.setStatus(NORMAL_STATUS);
        return comment;
    }

    private Comment ensureCommentExists(Long commentId) {
        Comment comment = commentMapper.selectOne(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getId, commentId)
                .eq(Comment::getStatus, NORMAL_STATUS)
                .last("LIMIT 1"));
        if (comment == null) {
            throw new BusinessException(404, "comment not found");
        }
        return comment;
    }

    private void ensureGameExists(Long gameId) {
        Long count = gameMapper.selectCount(new LambdaQueryWrapper<Game>()
                .eq(Game::getId, gameId)
                .eq(Game::getStatus, NORMAL_STATUS));
        if (count == 0) {
            throw new BusinessException(404, "game not found");
        }
    }

    private CommentVO toCommentVO(Comment comment, List<Comment> replies, Map<Long, User> users, Set<Long> likedIds) {
        User user = users.get(comment.getUserId());
        List<CommentReplyVO> replyVOs = replies.stream()
                .map(reply -> {
                    User replyUser = users.get(reply.getUserId());
                    return new CommentReplyVO(
                            String.valueOf(reply.getId()),
                            String.valueOf(reply.getUserId()),
                            replyUser == null ? "未知用户" : replyUser.getNickname(),
                            reply.getContent(),
                            reply.getRegion(),
                            reply.getCreatedAt()
                    );
                })
                .toList();
        return new CommentVO(
                String.valueOf(comment.getId()),
                String.valueOf(comment.getUserId()),
                user == null ? "未知用户" : user.getNickname(),
                comment.getContent(),
                comment.getLikeCount(),
                likedIds.contains(comment.getId()),
                comment.getRegion(),
                comment.getCreatedAt(),
                replyVOs
        );
    }

    private Map<Long, User> usersById(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, Function.identity()));
    }

    private Set<Long> likedCommentIds(Set<Long> commentIds) {
        return CurrentUser.optional()
                .map(user -> commentIds.isEmpty()
                        ? Set.<Long>of()
                        : commentLikeMapper.selectList(new LambdaQueryWrapper<CommentLike>()
                                .eq(CommentLike::getUserId, user.userId())
                                .in(CommentLike::getCommentId, commentIds))
                        .stream()
                        .map(CommentLike::getCommentId)
                        .collect(Collectors.toSet()))
                .orElse(Set.of());
    }

    private long normalizedSize(long pageSize) {
        return Math.min(Math.max(pageSize, 1), MAX_PAGE_SIZE);
    }
}
