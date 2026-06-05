package com.nhnacademy.accountapi.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank
        @Size(max = 25)
        String loginId,

        @NotBlank
        @Size(max = 255)
        String password
) {
}
