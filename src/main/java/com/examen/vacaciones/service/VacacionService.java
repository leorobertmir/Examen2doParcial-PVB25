package com.examen.vacaciones.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.examen.vacaciones.dto.VacacionDTO;
import com.examen.vacaciones.entity.Vacacion;
import com.examen.vacaciones.repository.VacacionRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class VacacionService {

    private final VacacionRepository vacacionRepository;

    public VacacionService(VacacionRepository vacacionRepository) {
        this.vacacionRepository = vacacionRepository;
    }

    public VacacionDTO crear(VacacionDTO vacacionDTO, String usuarioCreacion) {
        // TODO EXAMEN (PASO 1): validar que nombreEmpleado no sea null ni vacío.
        if (vacacionDTO.getNombreEmpleado() == null || vacacionDTO.getNombreEmpleado().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del empleado es obligatorio.");
        }

        // TODO EXAMEN (PASO 2): validar que fechaInicio y fechaFin no sean null.
        if (vacacionDTO.getFechaInicio() == null || vacacionDTO.getFechaFin() == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias.");
        }

        // TODO EXAMEN (PASO 3): validar regla de negocio: fechaFin NO puede ser menor que fechaInicio.
        if (vacacionDTO.getFechaFin().isBefore(vacacionDTO.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la fecha inicio.");
        }

        // TODO EXAMEN (PASO 4): convertir DTO a entidad usando convertirAEntidad(vacacionDTO).
        Vacacion entity = convertirAEntidad(vacacionDTO);

        // TODO EXAMEN (PASO 5): asignar estado "A" y usrCreacion con el header recibido.
        entity.setEstado("A");
        entity.setUsrCreacion(usuarioCreacion);

        // TODO EXAMEN (PASO 6): guardar en base con vacacionRepository.save(...).
        Vacacion vacacionGuardada = vacacionRepository.save(entity);

        // TODO EXAMEN (PASO 7): convertir la entidad guardada a DTO y retornar.
        return convertirADTO(vacacionGuardada);
    }

    public List<VacacionDTO> obtenerTodas() {
        // TODO EXAMEN (PASO 1): obtener todas las vacaciones usando vacacionRepository.findAll().
        List<Vacacion> listaEntidades = vacacionRepository.findAll();

        // TODO EXAMEN (PASO 2): mapear cada entidad a DTO con convertirADTO(...).
        // TODO EXAMEN (PASO 3): retornar la lista mapeada.
        return listaEntidades.stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public Optional<VacacionDTO> obtenerPorId(Integer idVacacion) {
        // TODO EXAMEN (PASO 1): buscar por id con vacacionRepository.findById(idVacacion).
        // TODO EXAMEN (PASO 2): si existe, mapear a DTO.
        // TODO EXAMEN (PASO 3): si no existe, retornar Optional.empty().
        return vacacionRepository.findById(idVacacion)
                .map(this::convertirADTO);
    }

    public Optional<VacacionDTO> actualizar(Integer idVacacion, VacacionDTO vacacionDTO, String usuarioModifica) {
        // TODO EXAMEN (PASO 1): buscar el registro por id.
        Optional<Vacacion> optVacacion = vacacionRepository.findById(idVacacion);

        // TODO EXAMEN (PASO 2): si no existe, retornar Optional.empty().
        if (optVacacion.isEmpty()) {
            return Optional.empty();
        }

        Vacacion vacacionExistente = optVacacion.get();

        // TODO EXAMEN (PASO 3): validar fechas (fechaFin >= fechaInicio) antes de guardar.
        if (vacacionDTO.getFechaFin().isBefore(vacacionDTO.getFechaInicio())) {
            throw new IllegalArgumentException("La fecha fin no puede ser anterior a la inicio.");
        }

        // TODO EXAMEN (PASO 4): actualizar campos editables: nombreEmpleado, fechaInicio, fechaFin, motivo.
        vacacionExistente.setNombreEmpleado(vacacionDTO.getNombreEmpleado());
        vacacionExistente.setFechaInicio(vacacionDTO.getFechaInicio());
        vacacionExistente.setFechaFin(vacacionDTO.getFechaFin());
        vacacionExistente.setMotivo(vacacionDTO.getMotivo());
        
        // TODO EXAMEN (PASO 5): actualizar usrUltModificacion con el header recibido.
        vacacionExistente.setUsrUltModificacion(usuarioModifica);
        
        // TODO EXAMEN (PASO 6): guardar entidad actualizada y mapear a DTO.
        Vacacion vacacionActualizada = vacacionRepository.save(vacacionExistente);
        return Optional.of(convertirADTO(vacacionActualizada));
    }

    public Optional<VacacionDTO> inactivar(Integer idVacacion, String usuarioModifica) {
        // TODO EXAMEN (PASO 1): buscar el registro por id.
        Optional<Vacacion> optVacacion = vacacionRepository.findById(idVacacion);

        if (optVacacion.isEmpty()) {
            return Optional.empty();
        }

        Vacacion vacacionExistente = optVacacion.get();

        // TODO EXAMEN (PASO 3): realizar baja lógica: estado = "I" (NO eliminar físicamente).
        vacacionExistente.setEstado("I");

        // TODO EXAMEN (PASO 4): asignar usrUltModificacion.
        vacacionExistente.setUsrUltModificacion(usuarioModifica);

        // TODO EXAMEN (PASO 5): guardar y retornar DTO actualizado.
        Vacacion vacacionGuardada = vacacionRepository.save(vacacionExistente);
        return Optional.of(convertirADTO(vacacionGuardada));
    }

    private VacacionDTO convertirADTO(Vacacion vacacion) {
        VacacionDTO dto = new VacacionDTO();
        dto.setIdVacacion(vacacion.getIdVacacion());
        dto.setNombreEmpleado(vacacion.getNombreEmpleado());
        dto.setFechaInicio(vacacion.getFechaInicio());
        dto.setFechaFin(vacacion.getFechaFin());
        dto.setMotivo(vacacion.getMotivo());
        dto.setEstado(vacacion.getEstado());
        return dto;
    }

    private Vacacion convertirAEntidad(VacacionDTO dto) {
        Vacacion entity = new Vacacion();
        entity.setIdVacacion(dto.getIdVacacion());
        entity.setNombreEmpleado(dto.getNombreEmpleado());
        entity.setFechaInicio(dto.getFechaInicio());
        entity.setFechaFin(dto.getFechaFin());
        entity.setMotivo(dto.getMotivo());
        entity.setEstado(dto.getEstado());
        return entity;
    }
}
