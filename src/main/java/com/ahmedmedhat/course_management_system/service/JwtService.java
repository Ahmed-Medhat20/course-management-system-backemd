package com.ahmedmedhat.course_management_system.service;

import jakarta.servlet.http.HttpServletRequest;

public interface JwtService {

    String generateToken(String email);

    String extractUsername(String token);

}
