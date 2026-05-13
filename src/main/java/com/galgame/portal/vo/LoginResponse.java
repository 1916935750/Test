package com.galgame.portal.vo;

public record LoginResponse(
        String token,
        UserInfoVO user
) {
}
