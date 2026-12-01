package com.cinebook.service.impl;

import com.cinebook.common.security.JwtService;
import com.cinebook.model.dto.request.UserLoginRequest;
import com.cinebook.model.dto.request.UserRegistrationRequest;
import com.cinebook.model.dto.response.UserLoginResponse;
import com.cinebook.model.dto.response.UserRegistrationResponse;
import com.cinebook.model.entity.Role;
import com.cinebook.model.entity.RoleName;
import com.cinebook.model.entity.User;
import com.cinebook.repository.RoleRepository;
import com.cinebook.repository.UserRepository;
import com.cinebook.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;

@Slf4j
@Service
public class UserService implements IUserService {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(JwtService jwtService, UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserRegistrationResponse registerUser(UserRegistrationRequest request){

        String email = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        String phoneNumber = request.getPhoneNumber().trim();

        // Check whether email already exists
        if (userRepository.existsByEmail(email)){
            throw new IllegalArgumentException("Email is already registered");
        }

        // Check whether phone number already exists
        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        User user = createNewUser(request, email, phoneNumber);

        // Save user
        User savedUser = userRepository.save(user);

        return new UserRegistrationResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getPhoneNumber(),
                "User registered successfully"
        );
    }

    private User createNewUser(UserRegistrationRequest request, String email, String phoneNumber){

        // Fetch the default CUSTOMER role
        Role customerRole = roleRepository.findByName(RoleName.CUSTOMER)
                .orElseThrow(() ->
                        new IllegalStateException("CUSTOMER role not found")
                );

        User user = new User();

        user.setName(request.getName().trim());
        user.setEmail(email);

        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(phoneNumber);

        user.setRoles(new HashSet<>());
        user.getRoles().add(customerRole);

        return user;

    }

    //TODO: One additional consideration for later: database unique constraints remain necessary because two concurrent registration requests can both pass the duplicate checks before either saves.

    @Override
    @Transactional(readOnly = true)
    public UserLoginResponse loginUser(UserLoginRequest request) {

        log.info("UserLoginRequest: {}", request);

        String email = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);

        // Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid email or password")
                );

//        log.info("User: {}", user);

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        // Check account status
        if (!user.isActive()) {
            throw new IllegalArgumentException("Your account is inactive");
        }

        List<String> roles = user.getRoles()
                .stream()
                .map(role -> role.getName().name())
                .toList();

        String token = jwtService.generateToken(email, roles);

        // JWT generation will be added in the next step.

        return new UserLoginResponse(
                token,
                "Bearer",
                86400,
                "Login successful"
        );

    }
}
