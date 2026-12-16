package com.clinicaveterinaria.clinicaveterinaria.controller;

import com.clinicaveterinaria.clinicaveterinaria.dto.DuenioRequest;
import com.clinicaveterinaria.clinicaveterinaria.dto.DuenioResponse;
import com.clinicaveterinaria.clinicaveterinaria.service.IDuenioService;
import io.swagger.v3.oas.annotations.Operation;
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
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Dueños")
@RestController
@RequestMapping("/api/duenios")
public class DuenioController {

    private final IDuenioService service;

    public DuenioController(IDuenioService service) {
        this.service = service;
    }

    @Operation(summary = "Lista los dueños con sus mascotas, ordenados por apellido")
    @GetMapping
    public List<DuenioResponse> listar() {
        return service.listar();
    }

    @Operation(summary = "Trae un dueño por id")
    @GetMapping("/{id}")
    public DuenioResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @Operation(summary = "Crea un dueño (el DNI no se puede repetir)")
    @PostMapping
    public ResponseEntity<DuenioResponse> crear(@Valid @RequestBody DuenioRequest request) {
        DuenioResponse creado = service.crear(request);
        return ResponseEntity.created(URI.create("/api/duenios/" + creado.id())).body(creado);
    }

    @Operation(summary = "Actualiza los datos de un dueño")
    @PutMapping("/{id}")
    public DuenioResponse actualizar(@PathVariable Long id, @Valid @RequestBody DuenioRequest request) {
        return service.actualizar(id, request);
    }

    @Operation(summary = "Elimina un dueño (solo si no tiene mascotas asociadas)")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
