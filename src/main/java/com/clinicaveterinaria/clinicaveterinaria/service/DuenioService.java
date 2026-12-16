package com.clinicaveterinaria.clinicaveterinaria.service;

import com.clinicaveterinaria.clinicaveterinaria.config.DemoProperties;
import com.clinicaveterinaria.clinicaveterinaria.dto.DuenioRequest;
import com.clinicaveterinaria.clinicaveterinaria.dto.DuenioResponse;
import com.clinicaveterinaria.clinicaveterinaria.dto.Mapper;
import com.clinicaveterinaria.clinicaveterinaria.exception.ConflictException;
import com.clinicaveterinaria.clinicaveterinaria.exception.LimitExceededException;
import com.clinicaveterinaria.clinicaveterinaria.exception.ResourceNotFoundException;
import com.clinicaveterinaria.clinicaveterinaria.model.Duenio;
import com.clinicaveterinaria.clinicaveterinaria.repository.IDuenioRepository;
import com.clinicaveterinaria.clinicaveterinaria.repository.IMascotaRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DuenioService implements IDuenioService {

    /** Orden alfabético en español: "Álvarez" va junto a "Acosta", no después de la Z. */
    private static final Comparator<DuenioResponse> POR_APELLIDO_Y_NOMBRE;

    static {
        Collator es = Collator.getInstance(Locale.forLanguageTag("es-AR"));
        es.setStrength(Collator.PRIMARY);
        POR_APELLIDO_Y_NOMBRE = Comparator.comparing(DuenioResponse::apellido, es)
                .thenComparing(DuenioResponse::nombre, es);
    }

    private final IDuenioRepository duenioRepo;
    private final IMascotaRepository mascotaRepo;
    private final DemoProperties demo;

    public DuenioService(IDuenioRepository duenioRepo, IMascotaRepository mascotaRepo, DemoProperties demo) {
        this.duenioRepo = duenioRepo;
        this.mascotaRepo = mascotaRepo;
        this.demo = demo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DuenioResponse> listar() {
        return duenioRepo.findAllByOrderByApellidoAscNombreAsc().stream()
                .map(Mapper::toResponse)
                .sorted(POR_APELLIDO_Y_NOMBRE)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DuenioResponse obtener(Long id) {
        return Mapper.toResponse(buscar(id));
    }

    @Override
    public DuenioResponse crear(DuenioRequest request) {
        if (demo.maxDuenios() > 0 && duenioRepo.count() >= demo.maxDuenios()) {
            throw new LimitExceededException("La demo admite hasta " + demo.maxDuenios()
                    + " dueños. Los datos se reinician automáticamente cada pocas horas.");
        }
        if (duenioRepo.existsByDni(request.dni().trim())) {
            throw new ConflictException("Ya existe un dueño con el DNI " + request.dni().trim());
        }
        Duenio duenio = new Duenio();
        Mapper.apply(request, duenio);
        return Mapper.toResponse(duenioRepo.save(duenio));
    }

    @Override
    public DuenioResponse actualizar(Long id, DuenioRequest request) {
        Duenio duenio = buscar(id);
        if (duenioRepo.existsByDniAndIdDuenioNot(request.dni().trim(), id)) {
            throw new ConflictException("Ya existe otro dueño con el DNI " + request.dni().trim());
        }
        Mapper.apply(request, duenio);
        return Mapper.toResponse(duenio);
    }

    @Override
    public void eliminar(Long id) {
        Duenio duenio = buscar(id);
        long mascotas = mascotaRepo.countByDuenioIdDuenio(id);
        if (mascotas > 0) {
            throw new ConflictException("No se puede eliminar a " + duenio.getNombre() + " " + duenio.getApellido()
                    + ": tiene " + mascotas + (mascotas == 1 ? " mascota asociada." : " mascotas asociadas."));
        }
        duenioRepo.delete(duenio);
    }

    private Duenio buscar(Long id) {
        return duenioRepo.findWithMascotasByIdDuenio(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un dueño con id " + id));
    }
}
