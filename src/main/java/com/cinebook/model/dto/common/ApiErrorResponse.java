package com.cinebook.model.dto.common;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiErrorResponse {

    private int status;
    private String errorCode;
    private String errorMessage;
    private String correlationId;
    private LocalDateTime timestamp;

}
