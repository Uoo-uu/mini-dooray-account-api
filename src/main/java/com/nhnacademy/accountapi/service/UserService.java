package com.nhnacademy.accountapi.service;

import com.nhnacademy.accountapi.dto.request.UserCreateRequest;
import com.nhnacademy.accountapi.dto.request.PasswordUpdateRequest;
import com.nhnacademy.accountapi.dto.request.UserEmailUpdateRequest;
import com.nhnacademy.accountapi.dto.response.UserAvailabilityResponse;
import com.nhnacademy.accountapi.dto.response.UserResponse;
import com.nhnacademy.accountapi.entity.UserStatus;

public interface UserService {

    UserResponse createUser(UserCreateRequest request);

    UserResponse getUser(Long userId);

    UserResponse getUserByLoginId(String loginId);

    UserAvailabilityResponse checkAvailability(String loginId, String email);

    void updateUserStatus(Long userId, UserStatus status);

    UserResponse updateUserEmail(Long userId, UserEmailUpdateRequest request);

    void updatePassword(Long userId, PasswordUpdateRequest request);

    void withdrawUser(Long userId);
}
