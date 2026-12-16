package com.clinicaveterinaria.clinicaveterinaria.dto;

public record MascotaResponse(Long id, String nombre, String especie, String raza, String color,
        DuenioResumen duenio) {

    public record DuenioResumen(Long id, String nombre, String apellido, String celular) {
    }
}
