package com.clinicaveterinaria.clinicaveterinaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para crear o actualizar un dueño. */
public record DuenioRequest(
        @NotBlank(message = "El DNI es obligatorio")
        @Pattern(regexp = "\\d{7,8}", message = "El DNI debe tener 7 u 8 dígitos, sin puntos")
        String dni,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre admite hasta 50 caracteres")
        String nombre,

        @NotBlank(message = "El apellido es obligatorio")
        @Size(max = 50, message = "El apellido admite hasta 50 caracteres")
        String apellido,

        @NotBlank(message = "El celular es obligatorio")
        @Pattern(regexp = "[0-9 +()-]{6,20}", message = "El celular solo admite números, espacios y los signos + ( ) -")
        String celular) {
}
