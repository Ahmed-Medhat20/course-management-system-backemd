package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.AuthResponse;
import com.ahmedmedhat.course_management_system.dto.LoginRequest;
import com.ahmedmedhat.course_management_system.dto.RegisterRequest;
import com.ahmedmedhat.course_management_system.dto.UserResponse;
import com.ahmedmedhat.course_management_system.entity.Role;
import com.ahmedmedhat.course_management_system.entity.User;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.ResourceNotFoundException;
import com.ahmedmedhat.course_management_system.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtServiceImpl jwtServiceImpl;

    public AuthServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtServiceImpl jwtServiceImpl) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtServiceImpl = jwtServiceImpl;
    }

    @Override
    @Transactional
    public UserResponse register(RegisterRequest registerRequest) {

        if (userRepository.existsByEmail(registerRequest.email()))
        {
            throw new DuplicateResource("An account with this email already exists");
        }
        User user = new User();
        user.setFirstName(registerRequest.firstName());
        user.setLastName(registerRequest.lastName());
        user.setEmail(registerRequest.email());
        user.setPassword(passwordEncoder.encode(registerRequest.password()));
        user.setRole(Role.STUDENT);


        User savedUser = userRepository.save(user);

        return mapToUserResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest loginRequest) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()
                )
        );

        User user = userRepository.findByEmail(loginRequest.email()).
                orElseThrow(()-> new ResourceNotFoundException("User not found"));

        String token = jwtServiceImpl.generateToken(user.getEmail());

        return new AuthResponse(token,"Bearer",mapToUserResponse(user));
    }

    private UserResponse mapToUserResponse(User  user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
