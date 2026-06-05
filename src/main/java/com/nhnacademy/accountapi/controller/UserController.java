package com.nhnacademy.accountapi.controller;

import com.nhnacademy.accountapi.dto.request.UserCreateRequest;
import com.nhnacademy.accountapi.dto.request.PasswordUpdateRequest;
import com.nhnacademy.accountapi.dto.request.UserEmailUpdateRequest;
import com.nhnacademy.accountapi.dto.request.UserStatusUpdateRequest;
import com.nhnacademy.accountapi.dto.response.UserAvailabilityResponse;
import com.nhnacademy.accountapi.dto.response.UserResponse;
import com.nhnacademy.accountapi.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        UserResponse response = userService.createUser(request);

        return ResponseEntity
                .created(URI.create("/api/users/" + response.userId()))
                .body(response);
    }

    @GetMapping
    public UserResponse getUserByLoginId(@RequestParam String loginId) {
        return userService.getUserByLoginId(loginId);
    }

    @GetMapping("/availability")
    public UserAvailabilityResponse checkAvailability(@RequestParam(required = false) String loginId,
                                                      @RequestParam(required = false) String email) {
        return userService.checkAvailability(loginId, email);
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PatchMapping("/{id}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateUserStatus(@PathVariable Long id,
                                 @Valid @RequestBody UserStatusUpdateRequest request) {
        userService.updateUserStatus(id, request.status());
    }

    @PatchMapping("/{id}/email")
    public UserResponse updateUserEmail(@PathVariable Long id,
                                        @Valid @RequestBody UserEmailUpdateRequest request) {
        return userService.updateUserEmail(id, request);
    }

    @PatchMapping("/{id}/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updatePassword(@PathVariable Long id,
                               @Valid @RequestBody PasswordUpdateRequest request) {
        userService.updatePassword(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void withdrawUser(@PathVariable Long id) {
        userService.withdrawUser(id);
    }
}
