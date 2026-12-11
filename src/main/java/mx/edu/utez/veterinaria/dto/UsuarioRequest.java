package mx.edu.utez.veterinaria.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import mx.edu.utez.veterinaria.model.Rol;

@Getter
@Setter
public class UsuarioRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 120, message = "El nombre admite máximo 120 caracteres")
    private String nombreCompleto;

    @NotBlank(message = "El usuario es obligatorio")
    @Pattern(regexp = "[A-Za-z0-9._-]{4,50}", message = "El usuario debe tener de 4 a 50 letras, números, punto, guion o guion bajo")
    private String usuario;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no es válido")
    @Size(max = 120, message = "El correo admite máximo 120 caracteres")
    private String correo;

    @Size(min = 8, max = 60, message = "La contraseña debe tener de 8 a 60 caracteres")
    private String contrasena;

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;

    private Long veterinarioId;
}
