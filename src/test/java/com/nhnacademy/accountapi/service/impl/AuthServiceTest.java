package com.nhnacademy.accountapi.service.impl;

import com.nhnacademy.accountapi.dto.request.LoginRequest;
import com.nhnacademy.accountapi.dto.response.LoginResponse;
import com.nhnacademy.accountapi.entity.User;
import com.nhnacademy.accountapi.entity.UserStatus;
import com.nhnacademy.accountapi.exception.InvalidCredentialsException;
import com.nhnacademy.accountapi.repository.UserRepository;
import com.nhnacademy.accountapi.service.LoginAttemptService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    BCryptPasswordEncoder passwordEncoder;
    @Mock
    LoginAttemptService loginAttemptService;

    @InjectMocks
    AuthServiceImpl authService;

    @Test
    @DisplayName("로그인에 성공하면 사용자 정보를 반환한다")
    void login_success() {
        User user = user(UserStatus.ACTIVE);
        when(userRepository.findByLoginId("user")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded")).thenReturn(true);

        LoginResponse response = authService.login(new LoginRequest("user", "password"));

        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.loginId()).isEqualTo("user");
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
        verify(loginAttemptService).recordSuccess("user");
    }

    @Test
    @DisplayName("존재하지 않는 사용자로 로그인하면 인증 실패 예외가 발생한다")
    void login_unknownUser() {
        when(userRepository.findByLoginId("user")).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest("user", "password");
        assertThatThrownBy(() -> authService.login(request)).isInstanceOf(InvalidCredentialsException.class);
        verify(loginAttemptService).recordFailure("user");
    }

    @Test
    @DisplayName("비밀번호가 일치하지 않으면 인증 실패 예외가 발생한다")
    void login_invalidPassword() {
        when(userRepository.findByLoginId("user")).thenReturn(Optional.of(user(UserStatus.ACTIVE)));
        when(passwordEncoder.matches("wrong-password", "encoded")).thenReturn(false);

        LoginRequest request = new LoginRequest("user", "wrong-password");
        assertThatThrownBy(() -> authService.login(request)).isInstanceOf(InvalidCredentialsException.class);
        verify(loginAttemptService).recordFailure("user");
    }

    @Test
    @DisplayName("휴면 사용자가 로그인하면 인증 실패 예외가 발생한다")
    void login_inactiveUser() {
        when(userRepository.findByLoginId("user")).thenReturn(Optional.of(user(UserStatus.DORMANT)));
        when(passwordEncoder.matches("password", "encoded")).thenReturn(true);

        LoginRequest request = new LoginRequest("user", "password");
        assertThatThrownBy(() -> authService.login(request)).isInstanceOf(InvalidCredentialsException.class);
        verify(loginAttemptService).recordFailure("user");
    }

    @Test
    @DisplayName("로그인 시도가 임시 잠금 상태면 사용자 조회 없이 인증 실패 예외가 발생한다")
    void login_locked() {
        when(loginAttemptService.isLocked("user")).thenReturn(true);

        LoginRequest request = new LoginRequest("user", "password");
        assertThatThrownBy(() -> authService.login(request)).isInstanceOf(InvalidCredentialsException.class);

        verify(userRepository, never()).findByLoginId("user");
        verify(loginAttemptService, never()).recordFailure("user");
        verify(loginAttemptService, never()).recordSuccess("user");
    }

    private User user(UserStatus status) {
        User user = new User("user", "user@test.com", "encoded");
        user.setStatus(status);
        ReflectionTestUtils.setField(user, "userId", 1L);
        return user;
    }
}
