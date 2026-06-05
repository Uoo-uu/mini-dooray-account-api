package com.nhnacademy.accountapi.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserEmailUpdateRequest(

        @NotBlank
        @Email
        @Size(max = 100)
        String email
) {

    public UserEmailUpdateRequest {
        email = email == null ? null : email.trim();
    }
}
