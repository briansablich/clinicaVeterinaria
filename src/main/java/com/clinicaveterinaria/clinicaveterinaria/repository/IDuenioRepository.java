package com.clinicaveterinaria.clinicaveterinaria.repository;

import com.clinicaveterinaria.clinicaveterinaria.model.Duenio;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IDuenioRepository extends JpaRepository<Duenio, Long> {

    @EntityGraph(attributePaths = "listaMascotas")
    List<Duenio> findAllByOrderByApellidoAscNombreAsc();

    @EntityGraph(attributePaths = "listaMascotas")
    Optional<Duenio> findWithMascotasByIdDuenio(Long idDuenio);

    boolean existsByDni(String dni);

    boolean existsByDniAndIdDuenioNot(String dni, Long idDuenio);
}
