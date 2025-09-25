package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.TipoServicioCnFormuDTO;
import org.core.otass.application.dto.TipoServicioDataRequestDto;
import org.core.otass.application.dto.TipoServicioListadoDTO;
import org.core.otass.application.dto.TipoServicioRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.FormularioPendienteException;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.FormularioEntity;
import org.core.otass.infrastructure.persistence.entity.FormularioOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaFormularioOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaFormularioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TipoServicioService {

        private final JpaTipoServicioRepository tipoServicioRepositorio;
        private final JpaEpsRepository epsRepository;
        private final JpaMaestroTipoRepository maestroTipoRepository;
        private final LogAuditoriaAccionesService logAuditoriaAccionesService;
        private final JpaFormularioRepository formularioRepository;
        private final JpaFormularioOrdenTrabajoRepository formularioOrdenTrabajoRepository;

        public Page<TipoServicioListadoDTO> tipoServicioListadoPaginado(Integer epsId, Integer tipoCuadrillaId,
                        Integer formulario, Integer pagina, Integer tamanioPagina) {

                Pageable pageable = PageRequest.of(pagina - 1, tamanioPagina);
                return tipoServicioRepositorio.tipoServicioListadoPaginado(epsId, tipoCuadrillaId, formulario,
                                pageable);

        }

        public List<TipoServicioCnFormuDTO> lstTipoServicioCnFormu(TipoServicioRequestDTO dto) {
                return tipoServicioRepositorio.lstTipoServicioCnFormu(
                                dto.getEpsId(),
                                dto.getFormularioId());
        }

        public List<TipoServicioCnFormuDTO> lstTipoServicioSinFormu(TipoServicioRequestDTO dto) {
                return tipoServicioRepositorio.lstTipoServicioSinFormu(
                                dto.getEpsId());
        }

        private Map<String, Object> generarValoresAuditoria(TipoServicioEntity entity) {
                Map<String, Object> valores = new LinkedHashMap<>();

                // Campos simples
                valores.put("tipoServicio", entity.getNombre());
                valores.put("descripcionServicio", entity.getDescripcion());
                valores.put("formato", entity.getFormato());

                // Relaciones: usar nombres o códigos representativos
                valores.put("formulario", entity.getFormulario() != null ? entity.getFormulario().getTitulo() : null);
                valores.put("tipoCuadrilla",
                                entity.getTipoCuadrilla() != null ? entity.getTipoCuadrilla().getDescripcion() : null);

                return valores;
        }

        @Transactional
        public Integer guardarTipoServicio(TipoServicioDataRequestDto dto) {
                TipoServicioEntity entity;
                String codAccion = "";
                String descActividad = "";
                Map<String, Object> valoresAntes = null;
                Map<String, Object> valoresDespues = null;
                if (dto.getId() != null && dto.getId() != 0) {
                        // Actualizar
                        entity = tipoServicioRepositorio.findById(dto.getId())
                                        .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));

                        // Capturar valores antes de modificar
                        valoresAntes = generarValoresAuditoria(entity);

                        codAccion = Constantes.ACCION_ACTUALIZACION;
                        descActividad = "Modificación de datos del tipo de servicio: ";
                } else {
                        // Crear nuevo
                        entity = new TipoServicioEntity();
                        entity.setEsEliminado(false);
                        entity.setFechaCreacion(LocalDateTime.now());
                        entity.setCodigo(generarNuevoCodigo());
                        codAccion = Constantes.ACCION_CREACION;
                        descActividad = "Registro de nuevo tipo de servicio: ";
                }

                entity.setNombre(dto.getNombre());
                entity.setDescripcion(dto.getDescripcion());
                entity.setFormato(dto.getFormato());
                entity.setFechaModificacion(LocalDateTime.now());

                // Relación EPS
                EpsEntity eps = epsRepository.findById(dto.getEpsId())
                                .orElseThrow(() -> new EntityNotFoundException("EPS no encontrada con ID: " + dto.getEpsId()));
                entity.setEpsEntity(eps);

                // Relación tipo cuadrilla
                MaestroTipoEntity cuadrilla = maestroTipoRepository.findById(dto.getTipoCuadrillaId())
                                .orElseThrow(() -> new EntityNotFoundException("Tipo cuadrilla no encontrado"));
                entity.setTipoCuadrilla(cuadrilla);

                TipoServicioEntity entityNuevo = tipoServicioRepositorio.save(entity);

                if (dto.getId() != null && dto.getId() != 0) {
                        valoresDespues = generarValoresAuditoria(entityNuevo);

                        // Detectar campos modificados
                        List<String> camposModificados = LogAuditoriaJson.detectarDiferencias(valoresAntes,
                                        valoresDespues);

                        // Serializar solo los campos modificados
                        String jsonAntes = LogAuditoriaJson.convertirAMapFiltradoJson(valoresAntes, camposModificados);
                        String jsonDespues = LogAuditoriaJson.convertirAMapFiltradoJson(valoresDespues,
                                        camposModificados);

                        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                                        Constantes.MODULO_TIPOSERVICIO,
                                        codAccion,
                                        descActividad + entityNuevo.getNombre(),
                                        "",
                                        jsonAntes,
                                        jsonDespues);
                } else {
                        // Auditoría de creación sin valores anteriores
                        logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                                        Constantes.MODULO_TIPOSERVICIO,
                                        codAccion,
                                        descActividad + entityNuevo.getNombre(),
                                        "",
                                        "",
                                        "");
                }
                return entity.getId();
        }

        private String generarNuevoCodigo() {
                Integer ultimo = tipoServicioRepositorio.obtenerUltimoNumeroCodigo();
                int nuevoNumero = (ultimo != null) ? ultimo + 1 : 1;
                return String.format("C%03d", nuevoNumero);
        }

        @Transactional
        public void eliminarTipoServicio(Integer id) {
                TipoServicioEntity entity = tipoServicioRepositorio.findById(id)
                                .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));

                entity.setEsEliminado(true);
                entity.setFechaModificacion(LocalDateTime.now());

                tipoServicioRepositorio.save(entity);

                logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                                Constantes.MODULO_TIPOSERVICIO,
                                Constantes.ACCION_ELIMINACION,
                                "Eliminación de tipo de servicio: " + entity.getNombre(),
                                "",
                                "",
                                "");
        }

        @Transactional
        public String asignarFormularioTipoServicio(Integer idTipoServicio, Integer idFormularioNuevo) {
                TipoServicioEntity tipoServicio = tipoServicioRepositorio.findById(idTipoServicio)
                                .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));

                // Verificar si el tipo de servicio tiene un formulario asignado
                FormularioEntity formularioActual = tipoServicio.getFormulario();
                Integer estado = 0;
                if (formularioActual != null) {
                        List<FormularioOrdenTrabajoEntity> pendientes = formularioOrdenTrabajoRepository
                                        .buscarPorFormularioTipoEstado(formularioActual.getId(), idTipoServicio, estado);

                        if (!pendientes.isEmpty()) {
                                List<String> numerosOrden = pendientes.stream()
                                                .map(fot -> fot.getOrdenTrabajo().getNumeroOrden())
                                                .toList();

                                String mensaje = "No se puede cambiar el formulario. El formulario actualmente asignado "
                                                + "tiene órdenes de trabajo pendientes.";
                                throw new FormularioPendienteException(mensaje, numerosOrden);
                        }
                }

                // Obtener el nuevo formulario si se proporciona
                FormularioEntity nuevoFormulario = null;
                if (idFormularioNuevo != null && idFormularioNuevo != 0) {
                        nuevoFormulario = formularioRepository.findById(idFormularioNuevo)
                                        .orElseThrow(() -> new EntityNotFoundException(
                                                        "Formulario no encontrado con ID: " + idFormularioNuevo));
                }

                tipoServicio.setFormulario(nuevoFormulario);
                tipoServicio.setFechaModificacion(LocalDateTime.now());
                tipoServicioRepositorio.save(tipoServicio);

                String tituloFormulario = (nuevoFormulario != null) ? nuevoFormulario.getTitulo()
                                : "Formulario removido";

                logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                                Constantes.MODULO_TIPOSERVICIO,
                                Constantes.ACCION_ELIMINACION,
                                "Asignación del formulario: " + tituloFormulario + " al tipo de servicio: "
                                                + tipoServicio.getNombre(),
                                "", "", "");

                return (nuevoFormulario != null)
                                ? "Formulario '" + nuevoFormulario.getTitulo() + "' asignado al tipo de servicio '"
                                                + tipoServicio.getNombre() + "'."
                                : "Formulario removido del tipo de servicio '" + tipoServicio.getNombre() + "'.";
        }

}
