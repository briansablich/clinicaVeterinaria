package com.clinicaveterinaria.clinicaveterinaria.controller;

import com.clinicaveterinaria.clinicaveterinaria.dto.MascotaRequest;
import com.clinicaveterinaria.clinicaveterinaria.dto.MascotaResponse;
import com.clinicaveterinaria.clinicaveterinaria.service.IMascotaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Mascotas")
@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    private final IMascotaService service;

    public MascotaController(IMascotaService service) {
        this.service = service;
    }

    @Operation(summary = "Lista las mascotas con su dueño; opcionalmente filtra por raza")
    @GetMapping
    public List<MascotaResponse> listar(
            @Parameter(description = "Texto contenido en la raza, sin distinguir mayúsculas")
            @RequestParam(required = false) String raza) {
        return service.listar(raza);
    }

    @Operation(summary = "Trae una mascota con los datos de su dueño")
    @GetMapping("/{id}")
    public MascotaResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crea una mascota asociada a un dueño existente")
    @PostMapping
    public ResponseEntity<MascotaResponse> crear(@Valid @RequestBody MascotaRequest request) {
        MascotaResponse creada = service.crear(request);
        return ResponseEntity.created(URI.create("/api/mascotas/" + creada.id())).body(creada);
    }

    @Operation(summary = "Actualiza una mascota (también permite cambiarle el dueño)")
    @PutMapping("/{id}")
    public MascotaResponse actualizar(@PathVariable Long id, @Valid @RequestBody MascotaRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Elimina una mascota")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
