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
import com.nhnacademy.accountapi.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@RequiredArgsConstructor
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Override
    public UserResponse createUser(UserCreateRequest request) {
        if (userRepository.existsByLoginId(request.loginId())) {
            throw new DuplicateLoginIdException();
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException();
        }

        User user = userRepository.save(new User(
                request.loginId(),
                request.email(),
                passwordEncoder.encode(request.password())
        ));

        return UserResponse.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        return UserResponse.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByLoginId(String loginId) {
        User user = userRepository.findByLoginId(loginId)
                .orElseThrow(UserNotFoundException::new);

        return UserResponse.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserAvailabilityResponse checkAvailability(String loginId, String email) {
        boolean hasLoginId = StringUtils.hasText(loginId);
        boolean hasEmail = StringUtils.hasText(email);

        if (!hasLoginId && !hasEmail) {
            throw new IllegalArgumentException("loginId 또는 email 중 하나는 필요합니다.");
        }

        Boolean loginIdAvailable = hasLoginId ? !userRepository.existsByLoginId(loginId.trim()) : null;
        Boolean emailAvailable = hasEmail ? !userRepository.existsByEmail(email.trim()) : null;

        return new UserAvailabilityResponse(loginIdAvailable, emailAvailable);
    }

    @Override
    public void updateUserStatus(Long userId, UserStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        user.setStatus(status);
    }

    @Override
    public UserResponse updateUserEmail(Long userId, UserEmailUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        String email = request.email();
        if (!user.getEmail().equals(email) && userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }

        user.updateEmail(email);

        return UserResponse.from(user);
    }

    @Override
    public void updatePassword(Long userId, PasswordUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        user.updatePassword(passwordEncoder.encode(request.newPassword()));
    }

    @Override
    public void withdrawUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        user.withdraw();
    }
}
