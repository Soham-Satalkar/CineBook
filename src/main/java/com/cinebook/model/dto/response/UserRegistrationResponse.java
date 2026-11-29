package com.cinebook.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserRegistrationResponse {

    private Long id;
    private String name;
    private String email;
    private String phoneNumber;
    private String message;
}