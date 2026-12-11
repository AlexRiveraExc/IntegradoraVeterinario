package mx.edu.utez.veterinaria.repository;

import mx.edu.utez.veterinaria.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findByCitaIdOrderByFechaPagoAsc(Long citaId);
}
