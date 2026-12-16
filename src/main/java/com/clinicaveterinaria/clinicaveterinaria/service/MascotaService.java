package com.clinicaveterinaria.clinicaveterinaria.service;

import com.clinicaveterinaria.clinicaveterinaria.config.DemoProperties;
import com.clinicaveterinaria.clinicaveterinaria.dto.Mapper;
import com.clinicaveterinaria.clinicaveterinaria.dto.MascotaRequest;
import com.clinicaveterinaria.clinicaveterinaria.dto.MascotaResponse;
import com.clinicaveterinaria.clinicaveterinaria.exception.LimitExceededException;
import com.clinicaveterinaria.clinicaveterinaria.exception.ResourceNotFoundException;
import com.clinicaveterinaria.clinicaveterinaria.model.Duenio;
import com.clinicaveterinaria.clinicaveterinaria.model.Mascota;
import com.clinicaveterinaria.clinicaveterinaria.repository.IDuenioRepository;
import com.clinicaveterinaria.clinicaveterinaria.repository.IMascotaRepository;
import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Transactional
public class MascotaService implements IMascotaService {

    private static final Comparator<MascotaResponse> POR_NOMBRE;

    static {
        Collator es = Collator.getInstance(Locale.forLanguageTag("es-AR"));
        es.setStrength(Collator.PRIMARY);
        POR_NOMBRE = Comparator.comparing(MascotaResponse::nombre, es);
    }

    private final IMascotaRepository mascotaRepo;
    private final IDuenioRepository duenioRepo;
    private final DemoProperties demo;

    public MascotaService(IMascotaRepository mascotaRepo, IDuenioRepository duenioRepo, DemoProperties demo) {
        this.mascotaRepo = mascotaRepo;
        this.duenioRepo = duenioRepo;
        this.demo = demo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MascotaResponse> listar(String raza) {
        List<Mascota> mascotas = StringUtils.hasText(raza)
                ? mascotaRepo.findByRazaContainingIgnoreCaseOrderByNombreAsc(raza.trim())
                : mascotaRepo.findAllByOrderByNombreAsc();
        return mascotas.stream().map(Mapper::toResponse).sorted(POR_NOMBRE).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MascotaResponse obtener(Long id) {
        return Mapper.toResponse(buscar(id));
    }

    @Override
    public MascotaResponse crear(MascotaRequest request) {
        if (demo.maxMascotas() > 0 && mascotaRepo.count() >= demo.maxMascotas()) {
            throw new LimitExceededException("La demo admite hasta " + demo.maxMascotas()
                    + " mascotas. Los datos se reinician automáticamente cada pocas horas.");
        }
        Mascota mascota = new Mascota();
        Mapper.apply(request, mascota, buscarDuenio(request.idDuenio()));
        return Mapper.toResponse(mascotaRepo.save(mascota));
    }

    @Override
    public MascotaResponse actualizar(Long id, MascotaRequest request) {
        Mascota mascota = buscar(id);
        Mapper.apply(request, mascota, buscarDuenio(request.idDuenio()));
        return Mapper.toResponse(mascota);
    }

    @Override
    public void eliminar(Long id) {
        mascotaRepo.delete(buscar(id));
    }

    private Mascota buscar(Long id) {
        return mascotaRepo.findWithDuenioByIdMascota(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una mascota con id " + id));
    }

    private Duenio buscarDuenio(Long idDuenio) {
        return duenioRepo.findById(idDuenio)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un dueño con id " + idDuenio));
    }
}
