package com.galgame.portal.vo;

public record UserInfoVO(
        Long id,
        String username,
        String nickname,
        String avatar
) {
}
