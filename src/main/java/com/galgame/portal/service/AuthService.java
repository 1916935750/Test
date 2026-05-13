package com.galgame.portal.service;

import com.galgame.portal.dto.LoginRequest;
import com.galgame.portal.dto.RegisterRequest;
import com.galgame.portal.vo.LoginResponse;

public interface AuthService {

    void register(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
