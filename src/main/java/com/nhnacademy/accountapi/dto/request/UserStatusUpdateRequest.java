package com.nhnacademy.accountapi.dto.request;

import com.nhnacademy.accountapi.entity.UserStatus;
import jakarta.validation.constraints.NotNull;

public record UserStatusUpdateRequest(

        @NotNull
        UserStatus status
) {
}
