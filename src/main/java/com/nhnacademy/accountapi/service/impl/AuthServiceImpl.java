package com.nhnacademy.accountapi.service.impl;

import com.nhnacademy.accountapi.dto.request.LoginRequest;
import com.nhnacademy.accountapi.dto.response.LoginResponse;
import com.nhnacademy.accountapi.entity.User;
import com.nhnacademy.accountapi.entity.UserStatus;
import com.nhnacademy.accountapi.exception.InvalidCredentialsException;
import com.nhnacademy.accountapi.repository.UserRepository;
import com.nhnacademy.accountapi.service.AuthService;
import com.nhnacademy.accountapi.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;

    @Override
    public LoginResponse login(LoginRequest request) {
        String loginId = request.loginId();

        if (loginAttemptService.isLocked(loginId)) {
            log.warn("로그인 임시 잠금 상태에서 로그인 시도: loginId={}", loginId);
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findByLoginId(request.loginId())
                .orElseThrow(() -> {
                    recordFailure(loginId, "UNKNOWN_USER");
                    return new InvalidCredentialsException();
                });

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            recordFailure(loginId, "PASSWORD_MISMATCH");
            throw new InvalidCredentialsException();
        }

        if (user.getStatus() != UserStatus.ACTIVE) {
            recordFailure(loginId, "INACTIVE_STATUS_" + user.getStatus());
            throw new InvalidCredentialsException();
        }

        loginAttemptService.recordSuccess(loginId);
        return LoginResponse.from(user);
    }

    private void recordFailure(String loginId, String reason) {
        loginAttemptService.recordFailure(loginId);
        log.warn("로그인 실패: loginId={}, reason={}", loginId, reason);
    }
}
