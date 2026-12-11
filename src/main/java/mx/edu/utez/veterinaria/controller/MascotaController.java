package mx.edu.utez.veterinaria.controller;

import jakarta.validation.Valid;
import mx.edu.utez.veterinaria.dto.*;
import mx.edu.utez.veterinaria.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/mascotas")
public class MascotaController {

    private final MascotaService servicio;
    private final ExpedienteService expedienteService;

    public MascotaController(MascotaService servicio, ExpedienteService expedienteService) {
        this.servicio = servicio;
        this.expedienteService = expedienteService;
    }

    @GetMapping
    public ResponseEntity<List<MascotaResponse>> listar(@RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(servicio.listar(nombre));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MascotaResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(servicio.obtener(id));
    }

    @GetMapping("/{id}/expediente")
    public ResponseEntity<ExpedienteResponse> expediente(@PathVariable Long id) {
        return ResponseEntity.ok(expedienteService.obtener(id));
    }

    @PostMapping
    public ResponseEntity<MascotaResponse> crear(@Valid @RequestBody MascotaRequest datos) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicio.crear(datos));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MascotaResponse> actualizar(@PathVariable Long id, @Valid @RequestBody MascotaRequest datos) {
        return ResponseEntity.ok(servicio.actualizar(id, datos));
    }
}
