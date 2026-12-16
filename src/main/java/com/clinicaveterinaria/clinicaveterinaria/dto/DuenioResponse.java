package com.clinicaveterinaria.clinicaveterinaria.dto;

import java.util.List;

public record DuenioResponse(Long id, String dni, String nombre, String apellido, String celular,
        List<MascotaResumen> mascotas) {

    public record MascotaResumen(Long id, String nombre, String especie, String raza, String color) {
    }
}
