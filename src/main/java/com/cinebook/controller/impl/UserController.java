package com.cinebook.controller.impl;

import com.cinebook.controller.IUserController;
import com.cinebook.model.dto.request.UserLoginRequest;
import com.cinebook.model.dto.request.UserRegistrationRequest;
import com.cinebook.model.dto.response.UserLoginResponse;
import com.cinebook.model.dto.response.UserRegistrationResponse;
import com.cinebook.service.IUserService;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class UserController implements IUserController {

    private final IUserService userService;

    public UserController(IUserService userService) {
        this.userService = userService;
    }

    @Override
    public ResponseEntity<UserRegistrationResponse> registerUser(
            UserRegistrationRequest request
    ) {

        log.info("UserController registerUser");

        UserRegistrationResponse response =
                userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @Override
    public ResponseEntity<UserLoginResponse> loginUser(UserLoginRequest request) {

        UserLoginResponse response = userService.loginUser(request);

        return ResponseEntity.ok(response);
    }

}