package com.cinebook.common.security;


import java.util.List;

public interface JwtService {

    String generateToken(String email, List<String> roles);

}
