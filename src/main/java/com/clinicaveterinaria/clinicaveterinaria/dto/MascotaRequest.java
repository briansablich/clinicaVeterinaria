package com.clinicaveterinaria.clinicaveterinaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Datos para crear o actualizar una mascota. */
public record MascotaRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 40, message = "El nombre admite hasta 40 caracteres")
        String nombre,

        @NotBlank(message = "La especie es obligatoria")
        @Size(max = 30, message = "La especie admite hasta 30 caracteres")
        String especie,

        @NotBlank(message = "La raza es obligatoria")
        @Size(max = 40, message = "La raza admite hasta 40 caracteres")
        String raza,

        @NotBlank(message = "El color es obligatorio")
        @Size(max = 30, message = "El color admite hasta 30 caracteres")
        String color,

        @NotNull(message = "La mascota debe tener un dueño")
        Long idDuenio) {
}
