package com.practica.todoapp.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "password_reset_tokens")
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private LocalDateTime expiracion;

    @Column(nullable = false)
    private boolean usado = false;

    public PasswordResetToken() {}

    public PasswordResetToken(String token, Usuario usuario, LocalDateTime expiracion) {
        this.token      = token;
        this.usuario    = usuario;
        this.expiracion = expiracion;
    }

    // Helpers
    public boolean estaExpirado() {
        return LocalDateTime.now().isAfter(expiracion);
    }

    // Getters y setters
    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }

    public String getToken()                      { return token; }
    public void setToken(String token)            { this.token = token; }

    public Usuario getUsuario()                   { return usuario; }
    public void setUsuario(Usuario usuario)       { this.usuario = usuario; }

    public LocalDateTime getExpiracion()          { return expiracion; }
    public void setExpiracion(LocalDateTime e)    { this.expiracion = e; }

    public boolean isUsado()                      { return usado; }
    public void setUsado(boolean usado)           { this.usado = usado; }
}