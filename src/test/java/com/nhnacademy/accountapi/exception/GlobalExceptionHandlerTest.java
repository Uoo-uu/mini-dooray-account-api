package com.nhnacademy.accountapi.exception;

import com.nhnacademy.accountapi.dto.response.ErrorResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("사용자 없음 예외를 404 응답으로 변환한다")
    void handleUserNotFoundException() {
        ResponseEntity<ErrorResponse> response = handler.handleUserNotFoundException(new UserNotFoundException());

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().code()).isEqualTo("USER_NOT_FOUND");
    }

    @Test
    @DisplayName("중복 로그인 아이디 예외를 409 응답으로 변환한다")
    void handleDuplicateLoginIdException() {
        ResponseEntity<ErrorResponse> response = handler.handleDuplicateLoginIdException(new DuplicateLoginIdException());

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody().code()).isEqualTo("DUPLICATE_LOGIN_ID");
    }

    @Test
    @DisplayName("중복 이메일 예외를 409 응답으로 변환한다")
    void handleDuplicateEmailException() {
        ResponseEntity<ErrorResponse> response = handler.handleDuplicateEmailException(new DuplicateEmailException());

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        assertThat(response.getBody().code()).isEqualTo("DUPLICATE_EMAIL");
    }

    @Test
    @DisplayName("인증 실패 예외를 401 응답으로 변환한다")
    void handleInvalidCredentialsException() {
        ResponseEntity<ErrorResponse> response = handler.handleInvalidCredentialsException(new InvalidCredentialsException());

        assertThat(response.getStatusCode().value()).isEqualTo(401);
        assertThat(response.getBody().code()).isEqualTo("INVALID_CREDENTIALS");
    }

    @Test
    @DisplayName("잘못된 인자 예외를 400 응답으로 변환한다")
    void handleIllegalArgumentException() {
        ResponseEntity<ErrorResponse> response = handler.handleIllegalArgumentException(new IllegalArgumentException("bad"));

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody().code()).isEqualTo("INVALID_REQUEST");
    }

    @Test
    @DisplayName("처리되지 않은 예외를 500 응답으로 변환한다")
    void handleException() {
        ResponseEntity<ErrorResponse> response = handler.handleException(new RuntimeException());

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().code()).isEqualTo("INTERNAL_SERVER_ERROR");
    }
}
