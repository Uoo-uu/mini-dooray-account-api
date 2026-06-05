package com.nhnacademy.accountapi.controller;

import com.nhnacademy.accountapi.dto.response.UserAvailabilityResponse;
import com.nhnacademy.accountapi.dto.response.UserResponse;
import com.nhnacademy.accountapi.entity.UserStatus;
import com.nhnacademy.accountapi.exception.DuplicateEmailException;
import com.nhnacademy.accountapi.exception.DuplicateLoginIdException;
import com.nhnacademy.accountapi.exception.UserNotFoundException;
import com.nhnacademy.accountapi.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    @Test
    @DisplayName("사용자 생성에 성공하면 201과 사용자 정보를 반환한다")
    void createUser_success() throws Exception {
        when(userService.createUser(any())).thenReturn(response());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "user",
                                  "email": "user@test.com",
                                  "password": "password"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.loginId").value("user"))
                .andExpect(jsonPath("$.email").value("user@test.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("사용자 생성 요청값이 올바르지 않으면 400을 반환한다")
    void createUser_badRequest() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "",
                                  "email": "bad",
                                  "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("중복된 로그인 아이디로 사용자 생성 시 409를 반환한다")
    void createUser_duplicateLoginId() throws Exception {
        when(userService.createUser(any())).thenThrow(new DuplicateLoginIdException());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "user",
                                  "email": "user@test.com",
                                  "password": "password"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_LOGIN_ID"));
    }

    @Test
    @DisplayName("중복된 이메일로 사용자 생성 시 409를 반환한다")
    void createUser_duplicateEmail() throws Exception {
        when(userService.createUser(any())).thenThrow(new DuplicateEmailException());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "loginId": "user",
                                  "email": "user@test.com",
                                  "password": "password"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_EMAIL"));
    }

    @Test
    @DisplayName("로그인 아이디로 사용자를 조회한다")
    void getUser_byLoginId() throws Exception {
        when(userService.getUserByLoginId("user")).thenReturn(response());

        mockMvc.perform(get("/api/users").param("loginId", "user"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loginId").value("user"))
                .andExpect(jsonPath("$.email").value("user@test.com"));
    }

    @Test
    @DisplayName("로그인 아이디와 이메일 사용 가능 여부를 조회한다")
    void checkAvailability_success() throws Exception {
        when(userService.checkAvailability("user", "new@test.com"))
                .thenReturn(new UserAvailabilityResponse(false, true));

        mockMvc.perform(get("/api/users/availability")
                        .param("loginId", "user")
                        .param("email", "new@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.loginIdAvailable").value(false))
                .andExpect(jsonPath("$.emailAvailable").value(true));
    }

    @Test
    @DisplayName("사용자 아이디로 사용자를 조회한다")
    void getUser_byUserId() throws Exception {
        when(userService.getUser(1L)).thenReturn(response());

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.loginId").value("user"));
    }

    @Test
    @DisplayName("존재하지 않는 사용자 조회 시 404를 반환한다")
    void getUser_notFound() throws Exception {
        when(userService.getUser(1L)).thenThrow(new UserNotFoundException());

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }

    @Test
    @DisplayName("사용자 상태 변경에 성공하면 204를 반환한다")
    void updateUserStatus_success() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/status", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "DORMANT"
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(userService).updateUserStatus(1L, UserStatus.DORMANT);
    }

    @Test
    @DisplayName("존재하지 않는 사용자 상태 변경 시 404를 반환한다")
    void updateUserStatus_notFound() throws Exception {
        doThrow(new UserNotFoundException())
                .when(userService).updateUserStatus(1L, UserStatus.DORMANT);

        mockMvc.perform(patch("/api/users/{id}/status", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "DORMANT"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("USER_NOT_FOUND"));
    }

    @Test
    @DisplayName("사용자 상태 변경 요청값이 올바르지 않으면 400을 반환한다")
    void updateUserStatus_badRequest() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/status", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_REQUEST"));
    }

    @Test
    @DisplayName("사용자 이메일 변경에 성공하면 변경된 사용자 정보를 반환한다")
    void updateUserEmail_success() throws Exception {
        UserResponse updated = new UserResponse(1L, "user", "new@test.com", UserStatus.ACTIVE, LocalDateTime.now());
        when(userService.updateUserEmail(eq(1L), any())).thenReturn(updated);

        mockMvc.perform(patch("/api/users/{id}/email", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "new@test.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("new@test.com"));
    }

    @Test
    @DisplayName("사용자 비밀번호 변경에 성공하면 204를 반환한다")
    void updatePassword_success() throws Exception {
        mockMvc.perform(patch("/api/users/{id}/password", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "password",
                                  "newPassword": "new-password"
                                }
                                """))
                .andExpect(status().isNoContent());

        verify(userService).updatePassword(eq(1L), any());
    }

    @Test
    @DisplayName("회원 탈퇴에 성공하면 204를 반환한다")
    void withdrawUser_success() throws Exception {
        mockMvc.perform(delete("/api/users/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(userService).withdrawUser(1L);
    }

    private UserResponse response() {
        return new UserResponse(1L, "user", "user@test.com", UserStatus.ACTIVE, LocalDateTime.now());
    }
}
