package com.ahmedmedhat.course_management_system.service;

import com.ahmedmedhat.course_management_system.dto.AuthResponse;
import com.ahmedmedhat.course_management_system.dto.LoginRequest;
import com.ahmedmedhat.course_management_system.dto.RegisterRequest;
import com.ahmedmedhat.course_management_system.dto.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest registerRequest);

    AuthResponse login(LoginRequest loginRequest);
}
