package mx.edu.utez.veterinaria.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import mx.edu.utez.veterinaria.model.MetodoPago;

import java.math.BigDecimal;

@Getter
@Setter
public class PagoRequest {

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a cero")
    @Digits(integer = 8, fraction = 2, message = "El monto admite máximo 2 decimales")
    private BigDecimal monto;

    @NotNull(message = "El método de pago es obligatorio")
    private MetodoPago metodo;

    @Size(max = 100, message = "La referencia admite máximo 100 caracteres")
    private String referencia;
}
