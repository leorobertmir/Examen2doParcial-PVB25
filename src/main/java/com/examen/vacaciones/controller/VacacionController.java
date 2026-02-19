package com.examen.vacaciones.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.examen.vacaciones.dto.VacacionDTO;
import com.examen.vacaciones.service.VacacionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vacaciones")
public class VacacionController {

    private final VacacionService vacacionService;

    public VacacionController(VacacionService vacacionService) {
        this.vacacionService = vacacionService;
    }

    @PostMapping
    public ResponseEntity<VacacionDTO> crear(
            @Valid @RequestBody VacacionDTO vacacionDTO,
            @RequestHeader(value = "usuario", defaultValue = "SYSTEM") String usuario) {
        // TODO EXAMEN: invocar vacacionService.crear(...) y responder con HTTP 201 + body.
        VacacionDTO nuevaVacacion = vacacionService.crear(vacacionDTO, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaVacacion);
    }

    @GetMapping
    public ResponseEntity<List<VacacionDTO>> obtenerTodas() {
        // TODO EXAMEN: invocar vacacionService.obtenerTodas() y responder con HTTP 200 + lista.
        List<VacacionDTO> lista = vacacionService.obtenerTodas();
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VacacionDTO> obtenerPorId(@PathVariable("id") Integer idVacacion) {
        // TODO EXAMEN: buscar por id, responder 200 si existe o 404 si no existe.
        return vacacionService.obtenerPorId(idVacacion)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<VacacionDTO> actualizar(
            @PathVariable("id") Integer idVacacion,
            @Valid @RequestBody VacacionDTO vacacionDTO,
            @RequestHeader(value = "usrModifica", defaultValue = "SYSTEM") String usuarioModifica) {
        // TODO EXAMEN: invocar vacacionService.actualizar(...), responder 200 si existe o 404 si no existe.
        return vacacionService.actualizar(idVacacion, vacacionDTO, usuarioModifica)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/inactivar")
    public ResponseEntity<VacacionDTO> inactivar(
            @PathVariable("id") Integer idVacacion,
            @RequestHeader(value = "usrModifica", defaultValue = "SYSTEM") String usuarioModifica) {
        // TODO EXAMEN: invocar vacacionService.inactivar(...), responder 200 si existe o 404 si no existe.
        return vacacionService.inactivar(idVacacion, usuarioModifica)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
