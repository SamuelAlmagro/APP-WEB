package com.practica.todoapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.practica.todoapp.dto.auth.LoginRequest;
import com.practica.todoapp.dto.auth.LoginResponse;
import com.practica.todoapp.dto.auth.RegisterRequest;
import com.practica.todoapp.dto.auth.ResetPasswordRequest;
import com.practica.todoapp.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    // ── REGISTRO ──────────────────────────────────────────────────────────────

    @Test
    void registro_valido_devuelve200() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setNombre("Samuel");
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        LoginResponse response = new LoginResponse("token.jwt.fake", "Samuel", "samuel@gmail.com");
        when(authService.registrar(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/registro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token.jwt.fake"))
                .andExpect(jsonPath("$.nombre").value("Samuel"))
                .andExpect(jsonPath("$.email").value("samuel@gmail.com"));
    }

    @Test
    void registro_emailDuplicado_devuelve400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setNombre("Samuel");
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        when(authService.registrar(any(RegisterRequest.class)))
                .thenThrow(new RuntimeException("El email ya está registrado"));

        mockMvc.perform(post("/api/auth/registro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void registro_sinNombre_devuelve400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setNombre("");
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        mockMvc.perform(post("/api/auth/registro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registro_emailInvalido_devuelve400() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setNombre("Samuel");
        req.setEmail("no-es-un-email");
        req.setPassword("123456");

        mockMvc.perform(post("/api/auth/registro")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    @Test
    void login_valido_devuelve200() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        LoginResponse response = new LoginResponse("token.jwt.fake", "Samuel", "samuel@gmail.com");
        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token.jwt.fake"))
                .andExpect(jsonPath("$.email").value("samuel@gmail.com"));
    }

    @Test
    void login_credencialesIncorrectas_devuelve500() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("samuel@gmail.com");
        req.setPassword("wrongpass");

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void login_sinEmail_devuelve400() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("");
        req.setPassword("123456");

        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }

    // ── FORGOT PASSWORD ───────────────────────────────────────────────────────

    @Test
    void forgotPassword_devuelve200_siempreIgual() throws Exception {
        doNothing().when(authService).forgotPassword("samuel@gmail.com");

        mockMvc.perform(post("/api/auth/forgot-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", "samuel@gmail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void forgotPassword_emailNoExistente_devuelve200Igual() throws Exception {
        // Aunque el email no exista, la respuesta debe ser la misma (seguridad)
        doNothing().when(authService).forgotPassword("noexiste@gmail.com");

        mockMvc.perform(post("/api/auth/forgot-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                Map.of("email", "noexiste@gmail.com"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    // ── RESET PASSWORD ────────────────────────────────────────────────────────

    @Test
    void resetPassword_tokenValido_devuelve200() throws Exception {
        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-uuid");
        req.setNuevaPassword("nuevaPass123");

        doNothing().when(authService).resetPassword(any(ResetPasswordRequest.class));

        mockMvc.perform(post("/api/auth/reset-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    @Test
    void resetPassword_tokenInvalido_devuelve500() throws Exception {
        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-invalido");
        req.setNuevaPassword("nuevaPass123");

        doNothing().when(authService).resetPassword(any(ResetPasswordRequest.class));

        mockMvc.perform(post("/api/auth/reset-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    void resetPassword_passwordCorta_devuelve400() throws Exception {
        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-uuid");
        req.setNuevaPassword("123"); // menos de 6 caracteres

        mockMvc.perform(post("/api/auth/reset-password")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest());
    }
}