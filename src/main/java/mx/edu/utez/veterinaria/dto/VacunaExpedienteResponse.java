package mx.edu.utez.veterinaria.dto;

import lombok.Getter;

import mx.edu.utez.veterinaria.model.AtencionAplicada;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class VacunaExpedienteResponse {

    private Long atencionAplicadaId;
    private Long citaId;
    private Long atencionId;
    private String vacuna;
    private LocalDateTime fechaAplicacion;
    private LocalDate proximaAplicacion;

    public static VacunaExpedienteResponse from(AtencionAplicada a) {
        VacunaExpedienteResponse dto = new VacunaExpedienteResponse();
        dto.atencionAplicadaId = a.getId();
        dto.citaId = a.getCita().getId();
        dto.atencionId = a.getAtencion().getId();
        dto.vacuna = a.getAtencion().getNombre();
        dto.fechaAplicacion = a.getFechaAplicacion();
        Integer intervalo = a.getAtencion().getIntervaloDias();
        dto.proximaAplicacion = intervalo == null ? null : a.getFechaAplicacion().toLocalDate().plusDays(intervalo);
        return dto;
    }
}
