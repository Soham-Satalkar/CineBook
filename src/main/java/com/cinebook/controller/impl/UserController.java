package com.cinebook.controller.impl;

import com.cinebook.controller.IUserController;
import com.cinebook.model.dto.request.UserRegistrationRequest;
import com.cinebook.model.dto.response.UserRegistrationResponse;
import com.cinebook.service.IUserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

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

        UserRegistrationResponse response =
                userService.registerUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}