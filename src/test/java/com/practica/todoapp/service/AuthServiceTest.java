package com.practica.todoapp.service;

import com.practica.todoapp.dto.auth.LoginRequest;
import com.practica.todoapp.dto.auth.LoginResponse;
import com.practica.todoapp.dto.auth.RegisterRequest;
import com.practica.todoapp.dto.auth.ResetPasswordRequest;
import com.practica.todoapp.model.PasswordResetToken;
import com.practica.todoapp.model.Usuario;
import com.practica.todoapp.repository.PasswordResetTokenRepository;
import com.practica.todoapp.repository.UsuarioRepository;
import com.practica.todoapp.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository            usuarioRepository;
    @Mock private PasswordResetTokenRepository tokenRepository;
    @Mock private PasswordEncoder              passwordEncoder;
    @Mock private JwtUtil                      jwtUtil;
    @Mock private AuthenticationManager        authManager;
    @Mock private EmailService                 emailService;

    @InjectMocks
    private AuthService authService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = new Usuario("Samuel", "samuel@gmail.com", "hashed123");
        usuario.setId(1L);
    }

    // ── REGISTRO ──────────────────────────────────────────────────────────────

    @Test
    void registrar_emailNuevo_devuelveToken() {
        RegisterRequest req = new RegisterRequest();
        req.setNombre("Samuel");
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        when(usuarioRepository.existsByEmail("samuel@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("hashed123");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(jwtUtil.generarToken("samuel@gmail.com")).thenReturn("token.jwt.fake");

        LoginResponse res = authService.registrar(req);

        assertThat(res.getToken()).isEqualTo("token.jwt.fake");
        assertThat(res.getNombre()).isEqualTo("Samuel");
        assertThat(res.getEmail()).isEqualTo("samuel@gmail.com");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void registrar_emailDuplicado_lanzaExcepcion() {
        RegisterRequest req = new RegisterRequest();
        req.setNombre("Samuel");
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        when(usuarioRepository.existsByEmail("samuel@gmail.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registrar(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("ya está registrado");

        verify(usuarioRepository, never()).save(any());
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    @Test
    void login_credencialesCorrectas_devuelveToken() {
        LoginRequest req = new LoginRequest();
        req.setEmail("samuel@gmail.com");
        req.setPassword("123456");

        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(null);
        when(usuarioRepository.findByEmail("samuel@gmail.com"))
                .thenReturn(Optional.of(usuario));
        when(jwtUtil.generarToken("samuel@gmail.com")).thenReturn("token.jwt.fake");

        LoginResponse res = authService.login(req);

        assertThat(res.getToken()).isEqualTo("token.jwt.fake");
        assertThat(res.getEmail()).isEqualTo("samuel@gmail.com");
    }

    @Test
    void login_credencialesIncorrectas_lanzaExcepcion() {
        LoginRequest req = new LoginRequest();
        req.setEmail("samuel@gmail.com");
        req.setPassword("wrongpass");

        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Credenciales incorrectas"));

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(BadCredentialsException.class);
    }

    // ── FORGOT PASSWORD ───────────────────────────────────────────────────────

    @Test
    void forgotPassword_emailExistente_enviaEmail() throws Exception {
        when(usuarioRepository.findByEmail("samuel@gmail.com"))
                .thenReturn(Optional.of(usuario));
        doNothing().when(tokenRepository).deleteByUsuarioId(1L);
        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenAnswer(i -> i.getArgument(0));

        authService.forgotPassword("samuel@gmail.com");

        verify(emailService, times(1))
                .enviarEmailRecuperacion(eq("samuel@gmail.com"), anyString());
    }

    @Test
    void forgotPassword_emailNoExistente_noHaceNada() throws Exception {
        when(usuarioRepository.findByEmail("noexiste@gmail.com"))
                .thenReturn(Optional.empty());

        authService.forgotPassword("noexiste@gmail.com");

        verify(emailService, never())
                .enviarEmailRecuperacion(anyString(), anyString());
        verify(tokenRepository, never()).save(any());
    }

    // ── RESET PASSWORD ────────────────────────────────────────────────────────

    @Test
    void resetPassword_tokenValido_actualizaPassword() {
        PasswordResetToken resetToken = new PasswordResetToken(
                "token-uuid",
                usuario,
                LocalDateTime.now().plusHours(1)
        );

        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-uuid");
        req.setNuevaPassword("nuevaPass123");

        when(tokenRepository.findByToken("token-uuid"))
                .thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("nuevaPass123")).thenReturn("hashed_nueva");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuario);
        when(tokenRepository.save(any(PasswordResetToken.class)))
                .thenReturn(resetToken);

        authService.resetPassword(req);

        assertThat(resetToken.isUsado()).isTrue();
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void resetPassword_tokenExpirado_lanzaExcepcion() {
        PasswordResetToken resetToken = new PasswordResetToken(
                "token-uuid",
                usuario,
                LocalDateTime.now().minusHours(1) // ya expirado
        );

        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-uuid");
        req.setNuevaPassword("nuevaPass123");

        when(tokenRepository.findByToken("token-uuid"))
                .thenReturn(Optional.of(resetToken));

        assertThatThrownBy(() -> authService.resetPassword(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("expirado");
    }

    @Test
    void resetPassword_tokenUsado_lanzaExcepcion() {
        PasswordResetToken resetToken = new PasswordResetToken(
                "token-uuid",
                usuario,
                LocalDateTime.now().plusHours(1)
        );
        resetToken.setUsado(true);

        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-uuid");
        req.setNuevaPassword("nuevaPass123");

        when(tokenRepository.findByToken("token-uuid"))
                .thenReturn(Optional.of(resetToken));

        assertThatThrownBy(() -> authService.resetPassword(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("utilizado");
    }

    @Test
    void resetPassword_tokenInvalido_lanzaExcepcion() {
        ResetPasswordRequest req = new ResetPasswordRequest();
        req.setToken("token-inexistente");
        req.setNuevaPassword("nuevaPass123");

        when(tokenRepository.findByToken("token-inexistente"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.resetPassword(req))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("inválido");
    }
}