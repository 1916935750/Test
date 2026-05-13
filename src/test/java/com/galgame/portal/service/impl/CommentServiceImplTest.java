package com.galgame.portal.service.impl;

import com.galgame.portal.dto.CommentRequest;
import com.galgame.portal.entity.Comment;
import com.galgame.portal.entity.User;
import com.galgame.portal.mapper.CommentLikeMapper;
import com.galgame.portal.mapper.CommentMapper;
import com.galgame.portal.mapper.GameMapper;
import com.galgame.portal.mapper.UserMapper;
import com.galgame.portal.security.LoginUser;
import com.galgame.portal.support.ClientIpResolver;
import com.galgame.portal.vo.CommentVO;
import com.galgame.portal.websocket.CommentWebSocketHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentServiceImplTest {

    private static final Long USER_ID = 2052939805667557378L;
    private static final Long COMMENT_ID = 2052947930252570625L;
    private static final Long GAME_ID = 1900000000000000239L;

    @Mock
    private CommentMapper commentMapper;
    @Mock
    private CommentLikeMapper commentLikeMapper;
    @Mock
    private GameMapper gameMapper;
    @Mock
    private UserMapper userMapper;
    @Mock
    private ClientIpResolver clientIpResolver;
    @Mock
    private CommentWebSocketHandler webSocketHandler;

    private CommentServiceImpl commentService;

    @BeforeEach
    void setUp() {
        commentService = new CommentServiceImpl(
                commentMapper,
                commentLikeMapper,
                gameMapper,
                userMapper,
                clientIpResolver,
                webSocketHandler
        );
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new LoginUser(USER_ID, "tester"), null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void replyAllowsSameUserAsParentAuthor() {
        Comment parent = new Comment();
        parent.setId(COMMENT_ID);
        parent.setGameId(GAME_ID);
        parent.setUserId(USER_ID);
        parent.setContent("parent");
        parent.setLikeCount(0);
        parent.setRegion("未知地区");

        User user = new User();
        user.setId(USER_ID);
        user.setNickname("tester");

        when(commentMapper.selectOne(any())).thenReturn(parent);
        when(clientIpResolver.resolve(ArgumentMatchers.any())).thenReturn("127.0.0.1");
        when(clientIpResolver.resolveRegion("127.0.0.1")).thenReturn("局域网");
        when(userMapper.selectBatchIds(anyCollection())).thenReturn(List.of(user));
        doAnswer(invocation -> {
            Comment reply = invocation.getArgument(0);
            reply.setId(2052947930252570626L);
            return 1;
        }).when(commentMapper).insert(any(Comment.class));

        CommentVO result = commentService.reply(
                COMMENT_ID,
                new CommentRequest("same user reply"),
                new MockHttpServletRequest()
        );

        assertThat(result.replies()).hasSize(1);
        assertThat(result.replies().getFirst().content()).isEqualTo("same user reply");
        verify(webSocketHandler).broadcast(GAME_ID, "comment.replied", 2052947930252570626L);
    }
}
