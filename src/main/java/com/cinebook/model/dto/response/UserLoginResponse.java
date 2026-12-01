package com.cinebook.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserLoginResponse {

    private String token;
    private String tokenType;
    private long expiresIn;
    private String message;
}