package mx.edu.utez.veterinaria.service;

import mx.edu.utez.veterinaria.dto.*;
import mx.edu.utez.veterinaria.exception.RecursoNoEncontradoException;
import mx.edu.utez.veterinaria.model.*;
import mx.edu.utez.veterinaria.repository.AtencionAplicadaRepository;
import mx.edu.utez.veterinaria.repository.CitaRepository;
import mx.edu.utez.veterinaria.repository.MascotaRepository;
import mx.edu.utez.veterinaria.repository.NotaClinicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
public class ExpedienteService {

    private static final Set<EstadoCita> ESTADOS_ATENDIDOS =
            Set.of(EstadoCita.EN_ATENCION, EstadoCita.POR_COBRAR, EstadoCita.CERRADA);

    private final MascotaRepository mascotaRepositorio;
    private final CitaRepository citaRepositorio;
    private final NotaClinicaRepository notaRepositorio;
    private final AtencionAplicadaRepository atencionAplicadaRepositorio;
    private final CitaService citaService;

    public ExpedienteService(MascotaRepository mascotaRepositorio, CitaRepository citaRepositorio,
                             NotaClinicaRepository notaRepositorio,
                             AtencionAplicadaRepository atencionAplicadaRepositorio, CitaService citaService) {
        this.mascotaRepositorio = mascotaRepositorio;
        this.citaRepositorio = citaRepositorio;
        this.notaRepositorio = notaRepositorio;
        this.atencionAplicadaRepositorio = atencionAplicadaRepositorio;
        this.citaService = citaService;
    }

    @Transactional(readOnly = true)
    public ExpedienteResponse obtener(Long mascotaId) {
        Mascota mascota = mascotaRepositorio.findById(mascotaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("La mascota con id " + mascotaId + " no existe"));

        List<Cita> citas = citaRepositorio.findByMascotaIdOrderByInicioDesc(mascotaId);
        List<Cita> atendidas = citas.stream().filter(c -> ESTADOS_ATENDIDOS.contains(c.getEstado())).toList();

        BigDecimal ultimoPeso = notaRepositorio.findTopByMascotaIdAndPesoKgNotNullOrderByFechaRegistroDesc(mascotaId)
                .map(NotaClinica::getPesoKg)
                .orElse(null);
        LocalDateTime ultimaVisita = atendidas.isEmpty() ? null : atendidas.get(0).getInicio();

        List<VacunaExpedienteResponse> vacunas = atencionAplicadaRepositorio
                .findByMascotaIdAndAtencionTipoOrderByFechaAplicacionDesc(mascotaId, TipoAtencion.VACUNA)
                .stream().map(VacunaExpedienteResponse::from).toList();

        List<CitaDetalleResponse> historial = citas.stream().map(citaService::armarDetalle).toList();

        return new ExpedienteResponse(
                MascotaResponse.from(mascota),
                DuenoResponse.from(mascota.getDueno()),
                ultimoPeso,
                ultimaVisita,
                citas.size(),
                atendidas.size(),
                vacunas,
                historial);
    }
}
