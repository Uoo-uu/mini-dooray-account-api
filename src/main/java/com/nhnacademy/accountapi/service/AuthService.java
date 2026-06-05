package com.nhnacademy.accountapi.service;

import com.nhnacademy.accountapi.dto.request.LoginRequest;
import com.nhnacademy.accountapi.dto.response.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
