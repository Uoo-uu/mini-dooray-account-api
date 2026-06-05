package com.nhnacademy.accountapi.dto.response;

import com.nhnacademy.accountapi.entity.User;
import com.nhnacademy.accountapi.entity.UserStatus;

import java.time.LocalDateTime;

public record UserResponse(
        Long userId,
        String loginId,
        String email,
        UserStatus status,
        LocalDateTime createdAt
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getLoginId(),
                user.getEmail(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
}
