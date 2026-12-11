package mx.edu.utez.veterinaria.service;

import mx.edu.utez.veterinaria.dto.*;
import mx.edu.utez.veterinaria.exception.ConflictoException;
import mx.edu.utez.veterinaria.exception.RecursoNoEncontradoException;
import mx.edu.utez.veterinaria.exception.ReglaNegocioException;
import mx.edu.utez.veterinaria.model.*;
import mx.edu.utez.veterinaria.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class CitaService {

    private static final int DURACION_DEFAULT = 30;
    private static final List<EstadoCita> ESTADOS_LIBRES = List.of(EstadoCita.CANCELADA, EstadoCita.NO_ASISTIO);

    private final CitaRepository repositorio;
    private final MascotaRepository mascotaRepositorio;
    private final VeterinarioRepository veterinarioRepositorio;
    private final NotaClinicaRepository notaRepositorio;
    private final AtencionAplicadaRepository atencionAplicadaRepositorio;
    private final UsoInsumoRepository usoInsumoRepositorio;
    private final PagoRepository pagoRepositorio;

    public CitaService(CitaRepository repositorio, MascotaRepository mascotaRepositorio,
                       VeterinarioRepository veterinarioRepositorio, NotaClinicaRepository notaRepositorio,
                       AtencionAplicadaRepository atencionAplicadaRepositorio,
                       UsoInsumoRepository usoInsumoRepositorio, PagoRepository pagoRepositorio) {
        this.repositorio = repositorio;
        this.mascotaRepositorio = mascotaRepositorio;
        this.veterinarioRepositorio = veterinarioRepositorio;
        this.notaRepositorio = notaRepositorio;
        this.atencionAplicadaRepositorio = atencionAplicadaRepositorio;
        this.usoInsumoRepositorio = usoInsumoRepositorio;
        this.pagoRepositorio = pagoRepositorio;
    }

    public List<CitaResponse> listar(LocalDate fecha, Long veterinarioId, Long mascotaId, EstadoCita estado) {
        List<Cita> citas = fecha == null
                ? repositorio.findAllByOrderByInicioDesc()
                : repositorio.findByInicioBetweenOrderByInicioAsc(fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
        return citas.stream()
                .filter(c -> veterinarioId == null || c.getVeterinario().getId().equals(veterinarioId))
                .filter(c -> mascotaId == null || c.getMascota().getId().equals(mascotaId))
                .filter(c -> estado == null || c.getEstado() == estado)
                .map(CitaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CitaDetalleResponse obtener(Long id) {
        return armarDetalle(buscar(id));
    }

    @Transactional
    public CitaResponse agendar(CitaRequest datos) {
        Veterinario veterinario = buscarVeterinario(datos.getVeterinarioId());
        if (!veterinario.isActivo()) {
            throw new ReglaNegocioException("El veterinario está inactivo y no puede recibir citas nuevas");
        }
        Cita cita = new Cita();
        programar(cita, datos, veterinario);
        return CitaResponse.from(repositorio.save(cita));
    }

    @Transactional
    public CitaResponse reprogramar(Long id, CitaRequest datos) {
        Cita cita = buscar(id);
        exigirEstado(cita, EstadoCita.PROGRAMADA, "Solo se puede reprogramar una cita programada");
        Veterinario veterinario = buscarVeterinario(datos.getVeterinarioId());
        boolean cambioVeterinario = !Objects.equals(cita.getVeterinario().getId(), veterinario.getId());
        if (cambioVeterinario && !veterinario.isActivo()) {
            throw new ReglaNegocioException("El veterinario está inactivo y no puede recibir citas nuevas");
        }
        programar(cita, datos, veterinario);
        return CitaResponse.from(repositorio.save(cita));
    }

    @Transactional
    public CitaDetalleResponse cambiarEstado(Long id, EstadoCita nuevo) {
        Cita cita = buscar(id);
        switch (nuevo) {
            case EN_ATENCION -> exigirEstado(cita, EstadoCita.PROGRAMADA, "Solo se puede iniciar una cita programada");
            case POR_COBRAR -> {
                exigirEstado(cita, EstadoCita.EN_ATENCION, "Solo se puede terminar una cita en atención");
                if (atencionAplicadaRepositorio.findByCitaIdOrderByFechaAplicacionAsc(id).isEmpty()) {
                    throw new ReglaNegocioException("Registra al menos una atención antes de terminar la cita");
                }
                cita.setTotal(armarDetalle(cita).getCargo());
                if (cita.getTotal().signum() == 0) {
                    nuevo = EstadoCita.CERRADA;
                }
            }
            case CANCELADA, NO_ASISTIO ->
                    exigirEstado(cita, EstadoCita.PROGRAMADA, "Solo se puede cancelar o marcar inasistencia de una cita programada");
            case CERRADA -> throw new ReglaNegocioException("La cita se cierra al registrar el pago completo");
            default -> throw new ReglaNegocioException("No se puede regresar una cita a " + nuevo);
        }
        cita.setEstado(nuevo);
        return armarDetalle(repositorio.save(cita));
    }

    @Transactional(readOnly = true)
    public List<PagoResponse> listarPagos(Long id) {
        buscar(id);
        return pagoRepositorio.findByCitaIdOrderByFechaPagoAsc(id).stream().map(PagoResponse::from).toList();
    }

    @Transactional
    public CitaDetalleResponse registrarPago(Long id, PagoRequest datos) {
        Cita cita = buscar(id);
        exigirEstado(cita, EstadoCita.POR_COBRAR, "Solo se puede cobrar una cita que está por cobrar");
        CitaDetalleResponse detalle = armarDetalle(cita);
        BigDecimal saldo = detalle.getSaldo();
        if (datos.getMonto().compareTo(saldo) > 0) {
            throw new ReglaNegocioException("El monto " + datos.getMonto() + " es mayor al saldo pendiente de " + saldo);
        }
        if (datos.getMetodo() != MetodoPago.EFECTIVO
                && (datos.getReferencia() == null || datos.getReferencia().isBlank())) {
            throw new ReglaNegocioException("Los pagos con " + datos.getMetodo() + " necesitan una referencia");
        }

        Pago pago = new Pago();
        pago.setCita(cita);
        pago.setMonto(datos.getMonto());
        pago.setMetodo(datos.getMetodo());
        pago.setReferencia(datos.getReferencia() == null ? null : datos.getReferencia().trim());
        pago.setFechaPago(LocalDateTime.now());
        pagoRepositorio.save(pago);

        if (datos.getMonto().compareTo(saldo) == 0) {
            cita.setEstado(EstadoCita.CERRADA);
            repositorio.save(cita);
        }
        return armarDetalle(cita);
    }

    public Cita buscar(Long id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("La cita con id " + id + " no existe"));
    }

    public void exigirEstado(Cita cita, EstadoCita esperado, String mensaje) {
        if (cita.getEstado() != esperado) {
            throw new ReglaNegocioException(mensaje + " (estado actual: " + cita.getEstado() + ")");
        }
    }

    public CitaDetalleResponse armarDetalle(Cita cita) {
        Long id = cita.getId();
        List<AtencionAplicada> atenciones = atencionAplicadaRepositorio.findByCitaIdOrderByFechaAplicacionAsc(id);
        List<UsoInsumo> usos = usoInsumoRepositorio.findByCitaIdOrderByFechaUsoAsc(id);
        BigDecimal importeAtenciones = atenciones.stream().map(AtencionAplicada::getPrecio).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal importeInsumos = usos.stream().map(UsoInsumo::getImporte).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal cargo = cita.getTotal() != null ? cita.getTotal() : importeAtenciones.add(importeInsumos);
        List<Pago> pagos = pagoRepositorio.findByCitaIdOrderByFechaPagoAsc(id);
        BigDecimal pagado = pagos.stream().map(Pago::getMonto).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CitaDetalleResponse(
                CitaResponse.from(cita),
                notaRepositorio.findByCitaIdOrderByFechaRegistroAsc(id).stream().map(NotaClinicaResponse::from).toList(),
                atenciones.stream().map(AtencionAplicadaResponse::from).toList(),
                usos.stream().map(UsoInsumoResponse::from).toList(),
                pagos.stream().map(PagoResponse::from).toList(),
                importeAtenciones,
                importeInsumos,
                cargo,
                pagado,
                cargo.subtract(pagado));
    }

    private void programar(Cita cita, CitaRequest datos, Veterinario veterinario) {
        Mascota mascota = mascotaRepositorio.findById(datos.getMascotaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("La mascota con id " + datos.getMascotaId() + " no existe"));
        int duracion = datos.getDuracionMinutos() == null ? DURACION_DEFAULT : datos.getDuracionMinutos();
        LocalDateTime inicio = datos.getInicio();
        LocalDateTime fin = inicio.plusMinutes(duracion);

        if (repositorio.existeTraslape(veterinario.getId(), inicio, fin, ESTADOS_LIBRES, cita.getId())) {
            throw new ConflictoException("El veterinario ya tiene una cita que se traslapa con ese horario");
        }

        cita.setMascota(mascota);
        cita.setVeterinario(veterinario);
        cita.setInicio(inicio);
        cita.setFin(fin);
        cita.setMotivo(datos.getMotivo().trim());
    }

    private Veterinario buscarVeterinario(Long id) {
        return veterinarioRepositorio.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El veterinario con id " + id + " no existe"));
    }
}
