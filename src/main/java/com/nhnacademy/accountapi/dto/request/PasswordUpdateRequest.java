package com.nhnacademy.accountapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String currentPassword,

        @NotBlank
        @Size(max = 255)
        String newPassword
) {
}
