package com.nhnacademy.accountapi.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import org.springframework.util.StringUtils;

@Getter
public enum UserStatus {

    ACTIVE("가입"),
    WITHDRAWN("탈퇴"),
    DORMANT("휴면");

    private final String description;

    UserStatus(String description) {
        this.description = description;
    }

    @JsonCreator
    public static UserStatus from(String value) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException("유효하지 않은 사용자 상태입니다: " + value);
        }

        try {
            return UserStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("유효하지 않은 사용자 상태입니다: " + value, e);
        }
    }
}
