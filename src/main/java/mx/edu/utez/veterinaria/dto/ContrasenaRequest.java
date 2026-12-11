package mx.edu.utez.veterinaria.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContrasenaRequest {

    @NotBlank(message = "La contraseña actual es obligatoria")
    private String actual;

    @NotBlank(message = "La contraseña nueva es obligatoria")
    @Size(min = 8, max = 60, message = "La contraseña debe tener de 8 a 60 caracteres")
    private String nueva;
}
