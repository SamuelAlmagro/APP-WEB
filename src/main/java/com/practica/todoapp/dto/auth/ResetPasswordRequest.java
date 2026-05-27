package com.practica.todoapp.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {

    @NotBlank(message = "El token no puede estar vacío")
    private String token;

    @NotBlank(message = "La contraseña no puede estar vacía")
    @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
    private String nuevaPassword;

    public String getToken()                  { return token; }
    public void setToken(String token)        { this.token = token; }

    public String getNuevaPassword()          { return nuevaPassword; }
    public void setNuevaPassword(String p)    { this.nuevaPassword = p; }
}