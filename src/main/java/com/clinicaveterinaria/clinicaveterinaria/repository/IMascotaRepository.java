package com.clinicaveterinaria.clinicaveterinaria.repository;

import com.clinicaveterinaria.clinicaveterinaria.model.Mascota;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IMascotaRepository extends JpaRepository<Mascota, Long> {

    @EntityGraph(attributePaths = "duenio")
    List<Mascota> findAllByOrderByNombreAsc();

    @EntityGraph(attributePaths = "duenio")
    List<Mascota> findByRazaContainingIgnoreCaseOrderByNombreAsc(String raza);

    @EntityGraph(attributePaths = "duenio")
    Optional<Mascota> findWithDuenioByIdMascota(Long idMascota);

    long countByDuenioIdDuenio(Long idDuenio);
}
