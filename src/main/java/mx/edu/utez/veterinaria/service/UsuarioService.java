package mx.edu.utez.veterinaria.service;

import mx.edu.utez.veterinaria.dto.ContrasenaRequest;
import mx.edu.utez.veterinaria.dto.LoginRequest;
import mx.edu.utez.veterinaria.dto.UsuarioRequest;
import mx.edu.utez.veterinaria.dto.UsuarioResponse;
import mx.edu.utez.veterinaria.exception.ConflictoException;
import mx.edu.utez.veterinaria.exception.CredencialesInvalidasException;
import mx.edu.utez.veterinaria.exception.RecursoNoEncontradoException;
import mx.edu.utez.veterinaria.exception.ReglaNegocioException;
import mx.edu.utez.veterinaria.model.Rol;
import mx.edu.utez.veterinaria.model.Usuario;
import mx.edu.utez.veterinaria.model.Veterinario;
import mx.edu.utez.veterinaria.repository.UsuarioRepository;
import mx.edu.utez.veterinaria.repository.VeterinarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UsuarioService {

    private static final long SIN_ID = -1L;

    private final UsuarioRepository repositorio;
    private final VeterinarioRepository veterinarioRepositorio;
    private final PasswordEncoder codificador;

    public UsuarioService(UsuarioRepository repositorio, VeterinarioRepository veterinarioRepositorio,
                          PasswordEncoder codificador) {
        this.repositorio = repositorio;
        this.veterinarioRepositorio = veterinarioRepositorio;
        this.codificador = codificador;
    }

    public List<UsuarioResponse> listar(Rol rol, Boolean activo) {
        return repositorio.findAllByOrderByNombreCompletoAsc().stream()
                .filter(u -> rol == null || u.getRol() == rol)
                .filter(u -> activo == null || u.isActivo() == activo)
                .map(UsuarioResponse::from)
                .toList();
    }

    public UsuarioResponse obtener(Long id) {
        return UsuarioResponse.from(buscar(id));
    }

    @Transactional
    public UsuarioResponse crear(UsuarioRequest datos) {
        if (datos.getContrasena() == null || datos.getContrasena().isBlank()) {
            throw new ReglaNegocioException("La contraseña es obligatoria al registrar un usuario");
        }
        Usuario usuario = new Usuario();
        usuario.setFechaRegistro(LocalDateTime.now());
        llenar(usuario, datos, SIN_ID);
        return UsuarioResponse.from(repositorio.save(usuario));
    }

    @Transactional
    public UsuarioResponse actualizar(Long id, UsuarioRequest datos) {
        Usuario usuario = buscar(id);
        if (usuario.getRol() == Rol.ADMINISTRADOR && datos.getRol() != Rol.ADMINISTRADOR && usuario.isActivo()) {
            exigirOtroAdministrador();
        }
        llenar(usuario, datos, id);
        return UsuarioResponse.from(repositorio.save(usuario));
    }

    @Transactional
    public UsuarioResponse cambiarActivo(Long id, boolean activo) {
        Usuario usuario = buscar(id);
        if (!activo && usuario.isActivo() && usuario.getRol() == Rol.ADMINISTRADOR) {
            exigirOtroAdministrador();
        }
        usuario.setActivo(activo);
        return UsuarioResponse.from(repositorio.save(usuario));
    }

    @Transactional
    public void cambiarContrasena(Long id, ContrasenaRequest datos) {
        Usuario usuario = buscar(id);
        if (!codificador.matches(datos.getActual(), usuario.getContrasena())) {
            throw new ReglaNegocioException("La contraseña actual no es correcta");
        }
        usuario.setContrasena(codificador.encode(datos.getNueva()));
        repositorio.save(usuario);
    }

    public UsuarioResponse iniciarSesion(LoginRequest datos) {
        Usuario usuario = repositorio.findByUsuarioIgnoreCase(datos.getUsuario().trim())
                .filter(u -> codificador.matches(datos.getContrasena(), u.getContrasena()))
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));
        if (!usuario.isActivo()) {
            throw new CredencialesInvalidasException("El usuario está desactivado");
        }
        return UsuarioResponse.from(usuario);
    }

    private Usuario buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El usuario con id " + id + " no existe"));
    }

    private void exigirOtroAdministrador() {
        if (repositorio.countByRolAndActivoTrue(Rol.ADMINISTRADOR) <= 1) {
            throw new ReglaNegocioException("Debe quedar al menos un administrador activo");
        }
    }

    private void llenar(Usuario usuario, UsuarioRequest datos, long id) {
        String nombreUsuario = datos.getUsuario().trim();
        String correo = datos.getCorreo().trim().toLowerCase();
        if (repositorio.existsByUsuarioIgnoreCaseAndIdNot(nombreUsuario, id)) {
            throw new ConflictoException("El usuario " + nombreUsuario + " ya está registrado");
        }
        if (repositorio.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ConflictoException("El correo " + correo + " ya está registrado");
        }

        Veterinario veterinario = null;
        if (datos.getRol() == Rol.VETERINARIO) {
            if (datos.getVeterinarioId() == null) {
                throw new ReglaNegocioException("Un usuario veterinario debe estar ligado a un veterinario");
            }
            veterinario = veterinarioRepositorio.findById(datos.getVeterinarioId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("El veterinario con id " + datos.getVeterinarioId() + " no existe"));
            if (repositorio.existsByVeterinarioIdAndIdNot(veterinario.getId(), id)) {
                throw new ConflictoException("El veterinario " + veterinario.getNombreCompleto() + " ya tiene un usuario");
            }
        } else if (datos.getVeterinarioId() != null) {
            throw new ReglaNegocioException("Solo los usuarios con rol VETERINARIO se ligan a un veterinario");
        }

        usuario.setNombreCompleto(datos.getNombreCompleto().trim());
        usuario.setUsuario(nombreUsuario);
        usuario.setCorreo(correo);
        usuario.setRol(datos.getRol());
        usuario.setVeterinario(veterinario);
        if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
            usuario.setContrasena(codificador.encode(datos.getContrasena()));
        }
    }
}
