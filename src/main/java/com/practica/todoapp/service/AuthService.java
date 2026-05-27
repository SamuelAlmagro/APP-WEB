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
import jakarta.mail.MessagingException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private final UsuarioRepository       usuarioRepository;
    private final PasswordResetTokenRepository tokenRepository;
    private final PasswordEncoder         passwordEncoder;
    private final JwtUtil                 jwtUtil;
    private final AuthenticationManager  authManager;
    private final EmailService            emailService;

    public AuthService(UsuarioRepository usuarioRepository,
                       PasswordResetTokenRepository tokenRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       AuthenticationManager authManager,
                       EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.tokenRepository   = tokenRepository;
        this.passwordEncoder   = passwordEncoder;
        this.jwtUtil           = jwtUtil;
        this.authManager       = authManager;
        this.emailService      = emailService;
    }

    //REGISTRO

    public LoginResponse registrar(RegisterRequest req) {
        if (usuarioRepository.existsByEmail(req.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        Usuario usuario = new Usuario(
                req.getNombre(),
                req.getEmail(),
                passwordEncoder.encode(req.getPassword())
        );

        usuarioRepository.save(usuario);

        String token = jwtUtil.generarToken(usuario.getEmail());
        return new LoginResponse(token, usuario.getNombre(), usuario.getEmail());
    }

    //LOGIN

    public LoginResponse login(LoginRequest req) {

        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        String token = jwtUtil.generarToken(usuario.getEmail());
        return new LoginResponse(token, usuario.getNombre(), usuario.getEmail());
    }

    //FORGOT PASSWORD

    @Transactional
    public void forgotPassword(String email) {
        usuarioRepository.findByEmail(email).ifPresent(usuario -> {
            tokenRepository.deleteByUsuarioId(usuario.getId());

            String token = UUID.randomUUID().toString();
            PasswordResetToken resetToken = new PasswordResetToken(
                    token,
                    usuario,
                    LocalDateTime.now().plusHours(1)
            );
            tokenRepository.save(resetToken);

            try {
                emailService.enviarEmailRecuperacion(email, token);
            } catch (MessagingException e) {
                throw new RuntimeException("Error al enviar el email de recuperación");
            }
        });
    }

    //RESET PASSWORD

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        PasswordResetToken resetToken = tokenRepository.findByToken(req.getToken())
                .orElseThrow(() -> new RuntimeException("Token inválido"));

        if (resetToken.estaExpirado()) {
            throw new RuntimeException("El token ha expirado");
        }

        if (resetToken.isUsado()) {
            throw new RuntimeException("El token ya ha sido utilizado");
        }

        Usuario usuario = resetToken.getUsuario();
        usuario.setPassword(passwordEncoder.encode(req.getNuevaPassword()));
        usuarioRepository.save(usuario);

        resetToken.setUsado(true);
        tokenRepository.save(resetToken);
    }
}