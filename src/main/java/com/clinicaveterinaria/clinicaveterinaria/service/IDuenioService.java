package com.clinicaveterinaria.clinicaveterinaria.service;

import com.clinicaveterinaria.clinicaveterinaria.dto.DuenioRequest;
import com.clinicaveterinaria.clinicaveterinaria.dto.DuenioResponse;
import java.util.List;

public interface IDuenioService {

    List<DuenioResponse> listar();

    DuenioResponse obtener(Long id);

    DuenioResponse crear(DuenioRequest request);

    DuenioResponse actualizar(Long id, DuenioRequest request);

    void eliminar(Long id);
}
