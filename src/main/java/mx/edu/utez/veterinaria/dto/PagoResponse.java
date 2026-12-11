package mx.edu.utez.veterinaria.dto;

import lombok.Getter;

import mx.edu.utez.veterinaria.model.MetodoPago;
import mx.edu.utez.veterinaria.model.Pago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class PagoResponse {

    private Long id;
    private Long citaId;
    private BigDecimal monto;
    private MetodoPago metodo;
    private String referencia;
    private LocalDateTime fechaPago;

    public static PagoResponse from(Pago p) {
        PagoResponse dto = new PagoResponse();
        dto.id = p.getId();
        dto.citaId = p.getCita().getId();
        dto.monto = p.getMonto();
        dto.metodo = p.getMetodo();
        dto.referencia = p.getReferencia();
        dto.fechaPago = p.getFechaPago();
        return dto;
    }
}
