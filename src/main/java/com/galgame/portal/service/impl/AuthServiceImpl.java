package com.galgame.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.galgame.portal.dto.LoginRequest;
import com.galgame.portal.dto.RegisterRequest;
import com.galgame.portal.entity.User;
import com.galgame.portal.exception.BusinessException;
import com.galgame.portal.mapper.UserMapper;
import com.galgame.portal.security.JwtTokenProvider;
import com.galgame.portal.service.AuthService;
import com.galgame.portal.vo.LoginResponse;
import com.galgame.portal.vo.UserInfoVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);
    private static final int NORMAL_STATUS = 1;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthServiceImpl(
            UserMapper userMapper,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest request) {
        log.info("Register request received: username={}", request.username());
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username()));
        if (count > 0) {
            throw new BusinessException("username already exists");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setNickname(request.nickname());
        user.setStatus(NORMAL_STATUS);
        userMapper.insert(user);
        log.info("User registered: userId={}, username={}", user.getId(), user.getUsername());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        log.info("Login request received: username={}", request.username());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.username())
                .eq(User::getStatus, NORMAL_STATUS)
                .last("LIMIT 1"));
        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
            log.warn("Login failed: username={}", request.username());
            throw new BusinessException("username or password is incorrect");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        log.info("Login succeeded: userId={}, username={}", user.getId(), user.getUsername());
        return new LoginResponse(token, toUserInfo(user));
    }

    private UserInfoVO toUserInfo(User user) {
        return new UserInfoVO(user.getId(), user.getUsername(), user.getNickname(), user.getAvatar());
    }
}
