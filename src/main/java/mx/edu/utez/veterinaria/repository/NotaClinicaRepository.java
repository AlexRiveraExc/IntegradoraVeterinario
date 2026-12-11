package mx.edu.utez.veterinaria.repository;

import mx.edu.utez.veterinaria.model.NotaClinica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotaClinicaRepository extends JpaRepository<NotaClinica, Long> {

    List<NotaClinica> findByCitaIdOrderByFechaRegistroAsc(Long citaId);

    Optional<NotaClinica> findTopByMascotaIdAndPesoKgNotNullOrderByFechaRegistroDesc(Long mascotaId);
}
