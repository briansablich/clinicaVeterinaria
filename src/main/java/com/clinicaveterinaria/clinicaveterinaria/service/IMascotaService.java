package com.clinicaveterinaria.clinicaveterinaria.service;

import com.clinicaveterinaria.clinicaveterinaria.dto.MascotaRequest;
import com.clinicaveterinaria.clinicaveterinaria.dto.MascotaResponse;
import java.util.List;

public interface IMascotaService {

    /** Lista todas las mascotas o, si se indica, solo las cuya raza contiene el texto. */
    List<MascotaResponse> listar(String raza);

    MascotaResponse obtener(Long id);

    MascotaResponse crear(MascotaRequest request);

    MascotaResponse actualizar(Long id, MascotaRequest request);

    void eliminar(Long id);
}
