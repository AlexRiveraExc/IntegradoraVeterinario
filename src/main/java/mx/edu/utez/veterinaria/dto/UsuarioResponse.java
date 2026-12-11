package mx.edu.utez.veterinaria.dto;

import lombok.Getter;

import mx.edu.utez.veterinaria.model.Rol;
import mx.edu.utez.veterinaria.model.Usuario;

import java.time.LocalDateTime;

@Getter
public class UsuarioResponse {

    private Long id;
    private String nombreCompleto;
    private String usuario;
    private String correo;
    private Rol rol;
    private Long veterinarioId;
    private String veterinario;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    public static UsuarioResponse from(Usuario u) {
        UsuarioResponse dto = new UsuarioResponse();
        dto.id = u.getId();
        dto.nombreCompleto = u.getNombreCompleto();
        dto.usuario = u.getUsuario();
        dto.correo = u.getCorreo();
        dto.rol = u.getRol();
        dto.veterinarioId = u.getVeterinario() == null ? null : u.getVeterinario().getId();
        dto.veterinario = u.getVeterinario() == null ? null : u.getVeterinario().getNombreCompleto();
        dto.activo = u.isActivo();
        dto.fechaRegistro = u.getFechaRegistro();
        return dto;
    }
}
