package com.clinicaveterinaria.clinicaveterinaria.dto;

import com.clinicaveterinaria.clinicaveterinaria.model.Duenio;
import com.clinicaveterinaria.clinicaveterinaria.model.Mascota;

/** Conversión entre entidades y DTOs: la API nunca expone las entidades JPA directamente. */
public final class Mapper {

    private Mapper() {
    }

    public static DuenioResponse toResponse(Duenio d) {
        return new DuenioResponse(d.getIdDuenio(), d.getDni(), d.getNombre(), d.getApellido(), d.getCelular(),
                d.getListaMascotas().stream()
                        .map(m -> new DuenioResponse.MascotaResumen(m.getIdMascota(), m.getNombre(),
                                m.getEspecie(), m.getRaza(), m.getColor()))
                        .toList());
    }

    public static MascotaResponse toResponse(Mascota m) {
        Duenio d = m.getDuenio();
        return new MascotaResponse(m.getIdMascota(), m.getNombre(), m.getEspecie(), m.getRaza(), m.getColor(),
                new MascotaResponse.DuenioResumen(d.getIdDuenio(), d.getNombre(), d.getApellido(), d.getCelular()));
    }

    public static void apply(DuenioRequest req, Duenio d) {
        d.setDni(req.dni().trim());
        d.setNombre(req.nombre().trim());
        d.setApellido(req.apellido().trim());
        d.setCelular(req.celular().trim());
    }

    public static void apply(MascotaRequest req, Mascota m, Duenio duenio) {
        m.setNombre(req.nombre().trim());
        m.setEspecie(req.especie().trim());
        m.setRaza(req.raza().trim());
        m.setColor(req.color().trim());
        m.setDuenio(duenio);
    }
}
