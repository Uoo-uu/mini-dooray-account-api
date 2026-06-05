package com.nhnacademy.accountapi.dto.response;

import com.nhnacademy.accountapi.entity.User;
import com.nhnacademy.accountapi.entity.UserStatus;

public record LoginResponse(
        Long userId,
        String loginId,
        String email,
        UserStatus status
) {

    public static LoginResponse from(User user) {
        return new LoginResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getEmail(),
                user.getStatus()
        );
    }
}
