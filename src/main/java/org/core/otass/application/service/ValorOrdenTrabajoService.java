package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.core.otass.application.dto.valorizacion.DetalleDTO;
import org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoRequestDTO;
import org.core.otass.application.dto.valorizacion.ListarValorOrdenTrabajoResponseDTO;
import org.core.otass.application.dto.valorizacion.RegistrarValorDetalleDTO;
import org.core.otass.application.dto.valorizacion.ValoracionesDetalleRequestDTO;
import org.core.otass.application.dto.valorizacion.ValoracionesDetalleResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.entity.ValorOrdenTrabajoDetalleEntity;
import org.core.otass.infrastructure.persistence.entity.ValorOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaValorOrdenTrabajoDetalleRepository;
import org.core.otass.infrastructure.persistence.repository.JpaValorOrdenTrabajoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ValorOrdenTrabajoService {
    
    private final JpaValorOrdenTrabajoRepository jpaValorOrdenTrabajoRepository;
    private final JpaValorOrdenTrabajoDetalleRepository jpaValorOrdenTrabajoDetalleRepository;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaMaterialRepository jpaMaterialRepository;
    private final JpaUsuarioRepository jpaUsuarioRepository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;
    private final JpaOrdenTrabajoRepository jpaOrdenTrabajoRepository;


    public ResponseEntity<?> listarValorOrdenTrabajoConFiltro(ListarValorOrdenTrabajoRequestDTO request){

        Pageable pageable = PageRequest.of(request.getPagina() - 1, request.getTamanioPagina());
        LocalDateTime fechaDesde = null;
        LocalDateTime fechaHasta = null;

        if (request.getFechaDesde() != null) {
            fechaDesde = request.getFechaDesde().atStartOfDay();
        }

        if (request.getFechaHasta() != null) {
            fechaHasta = request.getFechaHasta().atTime(23, 59, 59);
        }
        
        Page<ListarValorOrdenTrabajoResponseDTO> pagina = jpaValorOrdenTrabajoRepository.obtenerValoracionesConFiltro(request, pageable, fechaDesde, fechaHasta);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("datos", pagina.getContent());
        respuesta.put("total", pagina.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, pagina.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, pagina.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, pagina.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, pagina.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, pagina.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, pagina.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    public ResponseEntity<?> consultarValoracionDetalle(ValoracionesDetalleRequestDTO request) {
        ValoracionesDetalleResponseDTO response = new ValoracionesDetalleResponseDTO();
        OrdenTrabajoEntity orden = obtenerOrdenTrabajo(request.getOrdenTrabajoId());
        List<DetalleDTO> detalle;
        if(request.getTipoValorId() != null){
            MaestroTipoEntity tipoValor = jpaMaestroTipoRepository.findById(request.getTipoValorId())
                .orElseThrow(() -> new EntityNotFoundException("Tipo de valor no encontrado"));

            detalle = jpaValorOrdenTrabajoDetalleRepository
                .obtenerDetallePorOrdenTrabajoId(orden.getId(), tipoValor.getId());
        } else {
            detalle = jpaValorOrdenTrabajoDetalleRepository
                .obtenerDetalleMaterialesPorOrdenTrabajoId(orden.getId());
        }

        if (detalle.isEmpty()) {
            throw new EntityNotFoundException(
                    "No se encontraron registros para orden id: " + orden.getId());
        }
        response.setDetalle(detalle);
        response.setOrdenTrabajoId(orden.getId());

        ValorOrdenTrabajoEntity valorOrdenTrabajoEntity = jpaValorOrdenTrabajoRepository.findByOrdenTrabajo_Id(orden.getId())
                .orElseThrow(() -> new EntityNotFoundException("Valoracion no encontrado"));

        response.setCerrado(valorOrdenTrabajoEntity.getEsCerrado());
        return ResponseEntity.ok(response);
    }

    @Transactional
    public ResponseEntity<?> registrarValoracionDetalle(RegistrarValorDetalleDTO request) {
        OrdenTrabajoEntity orden = obtenerOrdenTrabajo(request.getOrdenTrabajoId());
        validarOrdenFinalizada(orden);

        UsuarioEntity usuario = obtenerUsuarioActual();
        MaestroTipoEntity tipoMaterial = obtenerTipoMaterial(request.getTipoValorId());

        // Buscar o crear valor orden
        ValorOrdenTrabajoEntity valorOrden =
                jpaValorOrdenTrabajoRepository.findByOrdenTrabajo_Id(orden.getId())
                        .orElseGet(() -> crearValorOrdenTrabajo(orden, usuario));

        actualizarValorOrden(valorOrden, tipoMaterial, request.getTotal(), usuario);

        jpaValorOrdenTrabajoRepository.save(valorOrden);

        ValorOrdenTrabajoDetalleEntity detalle =
                crearValorOrdenTrabajoDetalle(valorOrden, tipoMaterial, request, usuario);

        jpaValorOrdenTrabajoDetalleRepository.save(detalle);

        return ResponseEntity
                .ok(Map.of(Constantes.MENSAJE_LABEL, Constantes.REGISTRO_VALOR_DETALLE));
    }

    private OrdenTrabajoEntity obtenerOrdenTrabajo(Integer ordenTrabajoId) {
        return jpaOrdenTrabajoRepository.findByIdAndEsEliminadoFalse(ordenTrabajoId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Orden trabajo no encontrado o estado eliminado"));
    }

    private void validarOrdenFinalizada(OrdenTrabajoEntity orden) {
        if ("0006".equals(orden.getEstadoOrdenTrabajo().getCodigo())
                && "O001".equals(orden.getEstadoOrdenTrabajo().getIdentificador())) {
            throw new IllegalStateException("Estado debe ser finalizado");
        }
    }

    private UsuarioEntity obtenerUsuarioActual() {
        Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();
        return jpaUsuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.USUARIO_NO_ENCONTRADO));
    }

    private MaestroTipoEntity obtenerTipoMaterial(Integer tipoValorId) {
        return jpaMaestroTipoRepository.findById(tipoValorId).orElseThrow(
                () -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));
    }

    private ValorOrdenTrabajoEntity crearValorOrdenTrabajo(OrdenTrabajoEntity orden,
            UsuarioEntity usuario) {
        ValorOrdenTrabajoEntity valor = new ValorOrdenTrabajoEntity();
        valor.setFechaCreacion(LocalDateTime.now());
        valor.setEps(orden.getEps());
        valor.setOrdenTrabajo(orden);
        valor.setUsuarioRegistra(usuario);
        return valor;
    }

    private void actualizarValorOrden(ValorOrdenTrabajoEntity valor, MaestroTipoEntity tipo,
            Double total, UsuarioEntity usuario) {
        boolean esNuevo = valor.getId() == null;

        if (esNuevo) {
            asignarCostoPorTipo(valor, tipo, total);
        } else {
            valor.setFechaModificacion(LocalDateTime.now());
            valor.setUsuarioModifica(usuario);
            acumularCostoPorTipo(valor, tipo, total);
        }
    }

    private void asignarCostoPorTipo(ValorOrdenTrabajoEntity valor, MaestroTipoEntity tipo,
            Double total) {
        switch (tipo.getCodigo().trim()) {
            case "002" -> { // RQ
                validarIdentificador(tipo, "23");
                valor.setCostoRQ(total);
            }
            case "003" -> { // MT
                validarIdentificador(tipo, "23");
                valor.setCostoMT(total);
            }
            default -> throw new IllegalArgumentException(
                    "Tipo material debe ser maquinaria o material");
        }
    }

    private void acumularCostoPorTipo(ValorOrdenTrabajoEntity valor, MaestroTipoEntity tipo,
            Double total) {
        switch (tipo.getCodigo().trim()) {
            case "002" -> {
                validarIdentificador(tipo, "23");
                valor.setCostoRQ((valor.getCostoRQ() == null ? 0 : valor.getCostoRQ()) + total);
            }
            case "003" -> {
                validarIdentificador(tipo, "23");
                valor.setCostoMT((valor.getCostoMT() == null ? 0 : valor.getCostoMT()) + total);
            }
            default -> throw new IllegalArgumentException(
                    "Tipo material debe ser maquinaria o material");
        }
    }

    private void validarIdentificador(MaestroTipoEntity tipo, String esperado) {
        if (!esperado.equals(tipo.getIdentificador().trim())) {
            throw new IllegalArgumentException("Identificador inválido para tipo material");
        }
    }

    private ValorOrdenTrabajoDetalleEntity crearValorOrdenTrabajoDetalle(
            ValorOrdenTrabajoEntity valorOrden, MaestroTipoEntity tipo,
            RegistrarValorDetalleDTO request, UsuarioEntity usuario) {
        MaterialEntity material = jpaMaterialRepository.findById(request.getMaterialId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.MATERIAL_NO_ENCONTRADO));

        ValorOrdenTrabajoDetalleEntity detalle = new ValorOrdenTrabajoDetalleEntity();
        detalle.setValorOrden(valorOrden);
        detalle.setTipoValor(tipo);
        detalle.setMaterial(material);
        detalle.setValorMedida(request.getValorMedida());
        detalle.setSufijo("S/.");
        detalle.setCosto(request.getCosto());
        detalle.setEsEliminado(false);
        detalle.setFechaCreacion(LocalDateTime.now());
        detalle.setTotal(request.getTotal());
        detalle.setUsuarioRegistra(usuario);
        return detalle;
    }


    public ResponseEntity<?> eliminarDetalleValoracion(Integer id) {
        ValorOrdenTrabajoDetalleEntity detalle = jpaValorOrdenTrabajoDetalleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cargo no encontrado"));
        detalle.setEsEliminado(true);

        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        UsuarioEntity usuario = jpaUsuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
        detalle.setUsuarioModifica(usuario);
        detalle.setFechaModificacion(LocalDateTime.now());
        jpaValorOrdenTrabajoDetalleRepository.save(detalle);
        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_GESTIONPERSONAL, Constantes.ACCION_ELIMINACION,
                "Eliminación detalle valoracion id: " + detalle.getId(), "", "", "");
        return ResponseEntity
                .ok(Map.of(Constantes.MENSAJE_LABEL, "Detalle valoracion eliminado lógicamente"));
    }

    public ResponseEntity<?> cerrarValoracion(Integer id) {
        ValorOrdenTrabajoEntity valorOrdenTrabajoEntity =
                jpaValorOrdenTrabajoRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));

        if (valorOrdenTrabajoEntity.getEsCerrado()) {
            return ResponseEntity
                    .ok(Map.of(Constantes.MENSAJE_LABEL, "Valoracion ya se encuentra cerrada"));
        }
        UsuarioEntity usuario = obtenerUsuarioActual();
        valorOrdenTrabajoEntity.setEsCerrado(true);
        valorOrdenTrabajoEntity.setFechaModificacion(LocalDateTime.now());
        valorOrdenTrabajoEntity.setUsuarioModifica(usuario);

        jpaValorOrdenTrabajoRepository.save(valorOrdenTrabajoEntity);
        return ResponseEntity.ok(Map.of(Constantes.MENSAJE_LABEL, "Valoracion ha sido cerrada"));
    }

    public ResponseEntity<?> consultarValoracionHijos(Integer id) {
        OrdenTrabajoEntity orden = obtenerOrdenTrabajo(id);

        List<Integer> ordenTrabajoIds =
                jpaOrdenTrabajoRepository.findIdsOrdenesHijasByIdPadre(orden.getId());
        if (ordenTrabajoIds.isEmpty()) {
            return ResponseEntity.ok(Collections.emptyMap());
        }

        List<ListarValorOrdenTrabajoResponseDTO> hijos =
                jpaValorOrdenTrabajoRepository.obtenerValoracionesHijas(ordenTrabajoIds);

        ValorOrdenTrabajoEntity valoracionPadre =
                jpaValorOrdenTrabajoRepository.findByOrdenTrabajo_Id(id).orElseThrow(
                        () -> new EntityNotFoundException("Valoración padre no encontrada"));

        // Sumar totales de los hijos
        double totalHijos =
                hijos.stream().mapToDouble(ListarValorOrdenTrabajoResponseDTO::getTotal).sum();

        // Total final = hijos + padre
        double total =
                totalHijos + (valoracionPadre.getTotal() != null ? valoracionPadre.getTotal() : 0);

        Map<String, Object> resultado = new HashMap<>();
        resultado.put("hijos", hijos);
        resultado.put("total", total);

        return ResponseEntity.ok(resultado);
    }

    
}
