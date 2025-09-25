package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.MaestroSeguridadRequestDTO;
import org.core.otass.application.dto.MaestroSeguridadResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.MaestroSeguridadEntity;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroSeguridadRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MaestroSeguridadService {
    
    private final JpaMaestroSeguridadRepository repository;
    private final LogAuditoriaSeguridadService logAuditoriaSeguridadService;

    List<String> maestroAudit = List.of("maestroSeguridadId", "nombre", "valor", "descripcion");
    List<String> maestroAuditConEliminado = List.of("maestroSeguridadId", "nombre", "valor", "descripcion", "esEliminado");
    
    public Page<MaestroSeguridadResponseDTO> obtenerListaMaestroSeguridad(MaestroSeguridadRequestDTO request) {
        Pageable pageable = PageRequest.of(request.getPaginaActual() - 1, request.getItemsPorPagina());
        return repository.obtenerListaMaestroSeguridad(
            request.getEpsId(),
            request.getSistemaId(),
            request.getItem(),
            request.getCodigo(),
            request.getNombre(),
            request.getDescripcion(),
            request.getValor(),
            request.getEstado(),
            pageable
        );
    }

    public int registrarMaestroSeguridad(MaestroSeguridadRequestDTO request) {

        Integer codigo = repository.obtenerCodigoSeguridad(request.getEpsId(), request.getSistemaId(), request.getItem());
        String codigoFormateado = String.format("%04d", codigo);

        MaestroSeguridadEntity nuevoMaestro = new MaestroSeguridadEntity();
        nuevoMaestro.setEpsId(request.getEpsId());
        nuevoMaestro.setSistemaId(request.getSistemaId());
        nuevoMaestro.setItem(request.getItem());
        nuevoMaestro.setCodigo(codigoFormateado);
        nuevoMaestro.setNombre(request.getNombre());
        nuevoMaestro.setValor(request.getValor());
        nuevoMaestro.setDescripcion(request.getDescripcion());
        nuevoMaestro.setUsuarioRegistroId(request.getUsuario());
        nuevoMaestro.setFechaRegistro(LocalDateTime.now());
        nuevoMaestro.setEsEliminado(request.getEstado());
        MaestroSeguridadEntity savedEntity = repository.save(nuevoMaestro);

        // Registrar auditoría de seguridad
        // Extraer los campos relevantes del objeto guardado para el registro de auditoría
        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(savedEntity, maestroAudit);

        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_MAESTROS,
            Constantes.ACCION_SEG_CREACION,
            request.getItem() == 0 ? "Registro de Tabla Maestro de seguridad: " + request.getNombre() :   "Registro de Item Maestro de seguridad: " + request.getNombre(),
            "",
            valorNuevo,
            ""
        );

        return 200;
    }

    public Integer editarMaestroSeguridad(MaestroSeguridadRequestDTO request) {

        // Obtener valores anteriores del maestro de seguridad para registrar auditoría de seguridad
        MaestroSeguridadEntity maestroValorAnterior = repository.findByMaestroSeguridadId(request.getMaestroSeguridadId())
            .orElseThrow(() -> new IllegalArgumentException("Maestro de seguridad no encontrado o eliminado"));

        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(maestroValorAnterior, maestroAuditConEliminado);

        // Actualizar el maestro de seguridad
        Integer filasActualizadas = repository.editarMaestroSeguridad(
            request.getMaestroSeguridadId(),
            request.getNombre(),
            request.getValor(),
            request.getDescripcion(),
            request.getEstado(),
            request.getUsuario()
        );

        // Obtener los valores nuevos del maestro de seguridad para registrar auditoría de seguridad
        MaestroSeguridadEntity maestroValorNuevo = new MaestroSeguridadEntity();
        maestroValorNuevo.setMaestroSeguridadId(request.getMaestroSeguridadId());
        maestroValorNuevo.setNombre(request.getNombre());
        maestroValorNuevo.setValor(request.getValor());
        maestroValorNuevo.setDescripcion(request.getDescripcion());
        maestroValorNuevo.setEsEliminado(request.getEstado());

        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(maestroValorNuevo, maestroAuditConEliminado);

        // Registrar auditoría de seguridad
        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_MAESTROS,
            Constantes.ACCION_SEG_ACTUALIZACION,
            "Modificación de Item Maestro de seguridad: " + request.getNombre(),
            "",
            valorNuevo,
            valorAnterior
        );

        return filasActualizadas;
    }

    public Integer eliminarMaestroSeguridad(MaestroSeguridadRequestDTO request) {

        // Obtener valores anteriores del maestro de seguridad para registrar auditoría de seguridad
        MaestroSeguridadEntity maestroValorAnterior = repository.findByMaestroSeguridadId(request.getMaestroSeguridadId())
            .orElseThrow(() -> new IllegalArgumentException("Maestro de seguridad no encontrado o eliminado"));

        Integer filasEliminadas = repository.eliminarMaestroSeguridad(request.getMaestroSeguridadId(), request.getUsuario());

        // Registrar auditoría de seguridad
        logAuditoriaSeguridadService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_MAESTROS,
            Constantes.ACCION_SEG_ELIMINACION,
            maestroValorAnterior.getItem() == 0 ? "Eliminación de Tabla Maestro de seguridad: " + maestroValorAnterior.getNombre() : "Eliminación de Item Maestro de seguridad: " + maestroValorAnterior.getNombre(),
            "",
            "{ \"esEliminado\": \"true\" }",
            "{ \"esEliminado\": \"false\" }"
        );

        return filasEliminadas;
    }

    public List<MaestroSeguridadResponseDTO> obtenerItemsMaestro(Integer epsId, Integer sistemaId, String codigoTabla, String codigoItem){
        return repository.obtenerItemsMaestro(epsId, sistemaId, codigoTabla, codigoItem);
    }

    public Boolean validarMaestro(Integer epsId, Integer sistemaId, Integer maestroId, Integer item, String nombreMaestro){
        Integer cantidadDuplicados = repository.validarNombreMaestro(epsId, sistemaId, maestroId, item, nombreMaestro);
        return cantidadDuplicados > 0;
    }
}
