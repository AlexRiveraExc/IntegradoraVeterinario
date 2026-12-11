package mx.edu.utez.veterinaria.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@AllArgsConstructor
public class ExpedienteResponse {

    private MascotaResponse mascota;
    private DuenoResponse dueno;
    private BigDecimal ultimoPesoKg;
    private LocalDateTime ultimaVisita;
    private long totalCitas;
    private long citasAtendidas;
    private List<VacunaExpedienteResponse> vacunas;
    private List<CitaDetalleResponse> historial;
}
