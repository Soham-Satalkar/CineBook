package com.cinebook.service;

import com.cinebook.model.dto.request.UserLoginRequest;
import com.cinebook.model.dto.request.UserRegistrationRequest;
import com.cinebook.model.dto.response.UserLoginResponse;
import com.cinebook.model.dto.response.UserRegistrationResponse;

public interface IUserService {

    UserRegistrationResponse registerUser(UserRegistrationRequest request);

    UserLoginResponse loginUser(UserLoginRequest request);

}
