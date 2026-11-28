
package com.ahmedmedhat.course_management_system.controller;

import com.ahmedmedhat.course_management_system.dto.AuthResponse;
import com.ahmedmedhat.course_management_system.dto.LoginRequest;
import com.ahmedmedhat.course_management_system.dto.RegisterRequest;
import com.ahmedmedhat.course_management_system.dto.UserResponse;
import com.ahmedmedhat.course_management_system.exception.DuplicateResource;
import com.ahmedmedhat.course_management_system.exception.GlobalExceptionHandler;
import com.ahmedmedhat.course_management_system.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthControllerTest {

    private AuthService authService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {

        authService = mock(AuthService.class);

        AuthController controller = new AuthController(authService);

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void registerReturnsCreatedUser() throws Exception {

        UserResponse user = new UserResponse(
                1L,
                "Ahmed",
                "Medhat",
                "ahmed@test.com",
                "STUDENT"
        );

        when(authService.register(
                new RegisterRequest(
                        "Ahmed",
                        "Medhat",
                        "ahmed@test.com",
                        "password123"
                )
        )).thenReturn(user);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Ahmed",
                                    "lastName": "Medhat",
                                    "email": "ahmed@test.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Ahmed"))
                .andExpect(jsonPath("$.lastName").value("Medhat"))
                .andExpect(jsonPath("$.email").value("ahmed@test.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"));

        verify(authService).register(
                new RegisterRequest(
                        "Ahmed",
                        "Medhat",
                        "ahmed@test.com",
                        "password123"
                )
        );
    }

    @Test
    void loginReturnsAccessToken() throws Exception {

        UserResponse user = new UserResponse(
                1L,
                "Ahmed",
                "Medhat",
                "ahmed@test.com",
                "STUDENT"
        );

        AuthResponse response = new AuthResponse(
                "sample.jwt.token",
                "Bearer",
                user
        );

        when(authService.login(
                new LoginRequest("ahmed@test.com", "password123")
        )).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "ahmed@test.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken")
                        .value("sample.jwt.token"))
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email")
                        .value("ahmed@test.com"));

        verify(authService).login(
                new LoginRequest("ahmed@test.com", "password123")
        );
    }

    @Test
    void registerRejectsInvalidEmail() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Ahmed",
                                    "lastName": "Medhat",
                                    "email": "invalid-email",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void registerRejectsShortPassword() throws Exception {

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Ahmed",
                                    "lastName": "Medhat",
                                    "email": "ahmed@test.com",
                                    "password": "123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void loginRejectsMissingPassword() throws Exception {

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "ahmed@test.com",
                                    "password": ""
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void registerReturnsConflictWhenEmailAlreadyExists() throws Exception {

        when(authService.register(
                new RegisterRequest(
                        "Ahmed",
                        "Medhat",
                        "ahmed@test.com",
                        "password123"
                )
        )).thenThrow(
                new DuplicateResource("An account with this email already exists")
        );

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "firstName": "Ahmed",
                                    "lastName": "Medhat",
                                    "email": "ahmed@test.com",
                                    "password": "password123"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("An account with this email already exists"));
    }
}
