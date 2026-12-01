package com.cinebook.controller;

import com.cinebook.model.dto.request.UserLoginRequest;
import com.cinebook.model.dto.request.UserRegistrationRequest;
import com.cinebook.model.dto.response.UserLoginResponse;
import com.cinebook.model.dto.response.UserRegistrationResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping("/api/v1/auth")
public interface IUserController {

    @PostMapping("/register")
    ResponseEntity<UserRegistrationResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request
    );

    @PostMapping("/login")
    ResponseEntity<UserLoginResponse> loginUser(
            @Valid @RequestBody UserLoginRequest request
    );

}
