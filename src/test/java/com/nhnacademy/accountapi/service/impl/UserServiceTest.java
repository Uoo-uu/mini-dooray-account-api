package com.nhnacademy.accountapi.service.impl;

import com.nhnacademy.accountapi.dto.request.UserCreateRequest;
import com.nhnacademy.accountapi.dto.request.PasswordUpdateRequest;
import com.nhnacademy.accountapi.dto.request.UserEmailUpdateRequest;
import com.nhnacademy.accountapi.dto.response.UserAvailabilityResponse;
import com.nhnacademy.accountapi.dto.response.UserResponse;
import com.nhnacademy.accountapi.entity.User;
import com.nhnacademy.accountapi.entity.UserStatus;
import com.nhnacademy.accountapi.exception.DuplicateEmailException;
import com.nhnacademy.accountapi.exception.DuplicateLoginIdException;
import com.nhnacademy.accountapi.exception.InvalidCredentialsException;
import com.nhnacademy.accountapi.exception.UserNotFoundException;
import com.nhnacademy.accountapi.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    UserRepository userRepository;
    @Mock
    BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    UserServiceImpl userService;

    @Test
    @DisplayName("사용자 생성에 성공하면 사용자 정보를 반환한다")
    void createUser_success() {
        UserCreateRequest request = new UserCreateRequest("user", "user@test.com", "password");
        User user = user("user", "user@test.com", "encoded");

        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse response = userService.createUser(request);

        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.loginId()).isEqualTo("user");
        assertThat(response.email()).isEqualTo("user@test.com");
        assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
    }

    @Test
    @DisplayName("중복된 로그인 아이디로 사용자 생성 시 예외가 발생한다")
    void createUser_duplicateLoginId() {
        UserCreateRequest request = new UserCreateRequest("user", "user@test.com", "password");

        when(userRepository.existsByLoginId("user")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateLoginIdException.class);
    }

    @Test
    @DisplayName("중복된 이메일로 사용자 생성 시 예외가 발생한다")
    void createUser_duplicateEmail() {
        UserCreateRequest request = new UserCreateRequest("user", "user@test.com", "password");

        when(userRepository.existsByEmail("user@test.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    @DisplayName("사용자 아이디로 사용자를 조회한다")
    void getUser_byUserId() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user("user", "user@test.com", "encoded")));

        UserResponse response = userService.getUser(1L);

        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.loginId()).isEqualTo("user");
    }

    @Test
    @DisplayName("존재하지 않는 사용자 아이디로 조회 시 예외가 발생한다")
    void getUser_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUser(1L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("로그인 아이디로 사용자를 조회한다")
    void getUser_byLoginId() {
        when(userRepository.findByLoginId("user")).thenReturn(Optional.of(user("user", "user@test.com", "encoded")));

        UserResponse response = userService.getUserByLoginId("user");

        assertThat(response.loginId()).isEqualTo("user");
    }

    @Test
    @DisplayName("존재하지 않는 로그인 아이디로 조회 시 예외가 발생한다")
    void getUserByLoginId_notFound() {
        when(userRepository.findByLoginId("user")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserByLoginId("user"))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("로그인 아이디와 이메일 사용 가능 여부를 조회한다")
    void checkAvailability_success() {
        when(userRepository.existsByLoginId("user")).thenReturn(true);
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);

        UserAvailabilityResponse response = userService.checkAvailability("user", "new@test.com");

        assertThat(response.loginIdAvailable()).isFalse();
        assertThat(response.emailAvailable()).isTrue();
    }

    @Test
    @DisplayName("사용 가능 여부 조회 조건이 없으면 예외가 발생한다")
    void checkAvailability_emptyCondition() {
        assertThatThrownBy(() -> userService.checkAvailability(null, " "))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("사용자 상태를 변경한다")
    void updateUserStatus_success() {
        User user = user("user", "user@test.com", "encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.updateUserStatus(1L, UserStatus.DORMANT);

        assertThat(user.getStatus()).isEqualTo(UserStatus.DORMANT);
        verify(userRepository).findById(1L);
    }

    @Test
    @DisplayName("존재하지 않는 사용자 상태 변경 시 예외가 발생한다")
    void updateUserStatus_notFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateUserStatus(1L, UserStatus.DORMANT))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    @DisplayName("사용자 이메일을 변경한다")
    void updateUserEmail_success() {
        User user = user("user", "user@test.com", "encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("new@test.com")).thenReturn(false);

        UserResponse response = userService.updateUserEmail(1L, new UserEmailUpdateRequest("new@test.com"));

        assertThat(response.email()).isEqualTo("new@test.com");
        assertThat(user.getEmail()).isEqualTo("new@test.com");
    }

    @Test
    @DisplayName("중복된 이메일로 변경하면 예외가 발생한다")
    void updateUserEmail_duplicateEmail() {
        User user = user("user", "user@test.com", "encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmail("other@test.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUserEmail(1L, new UserEmailUpdateRequest("other@test.com")))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    @DisplayName("사용자 비밀번호를 변경한다")
    void updatePassword_success() {
        User user = user("user", "user@test.com", "encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password", "encoded")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-encoded");

        userService.updatePassword(1L, new PasswordUpdateRequest("password", "new-password"));

        assertThat(user.getPassword()).isEqualTo("new-encoded");
    }

    @Test
    @DisplayName("현재 비밀번호가 일치하지 않으면 비밀번호 변경에 실패한다")
    void updatePassword_invalidCurrentPassword() {
        User user = user("user", "user@test.com", "encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "encoded")).thenReturn(false);

        assertThatThrownBy(() -> userService.updatePassword(1L,
                new PasswordUpdateRequest("wrong-password", "new-password")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("회원 탈퇴 시 사용자 상태를 WITHDRAWN으로 변경한다")
    void withdrawUser_success() {
        User user = user("user", "user@test.com", "encoded");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.withdrawUser(1L);

        assertThat(user.getStatus()).isEqualTo(UserStatus.WITHDRAWN);
    }

    private User user(String loginId, String email, String password) {
        User user = new User(loginId, email, password);
        ReflectionTestUtils.setField(user, "userId", 1L);
        ReflectionTestUtils.setField(user, "createdAt", LocalDateTime.now());
        return user;
    }
}
