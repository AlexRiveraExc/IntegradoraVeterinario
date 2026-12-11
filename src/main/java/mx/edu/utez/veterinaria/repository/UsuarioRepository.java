package mx.edu.utez.veterinaria.repository;

import mx.edu.utez.veterinaria.model.Rol;
import mx.edu.utez.veterinaria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsuarioIgnoreCase(String usuario);

    boolean existsByUsuarioIgnoreCaseAndIdNot(String usuario, Long id);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    boolean existsByVeterinarioIdAndIdNot(Long veterinarioId, Long id);

    long countByRolAndActivoTrue(Rol rol);

    List<Usuario> findAllByOrderByNombreCompletoAsc();
}
