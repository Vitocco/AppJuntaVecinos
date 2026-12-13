package com.zaror.auth.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Recuperar contraseña: se valida el email junto con la fecha de nacimiento ("yyyy-MM-dd")
public record RecuperarRequest(
        @NotBlank(message = "El email es obligatorio") @Email(message = "Email inválido") String email,
        @NotNull(message = "La fecha de nacimiento es obligatoria") LocalDate fechaNacimiento,
        @NotBlank(message = "La nueva contraseña es obligatoria")
        @Size(min = 4, message = "La contraseña debe tener al menos 4 caracteres") String nuevaPassword) {
}
