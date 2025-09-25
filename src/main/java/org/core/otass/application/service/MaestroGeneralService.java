package org.core.otass.application.service;

import org.core.otass.application.dto.MaestroGeneralDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.MaestroGeneralException;
import org.core.otass.domain.model.MaestroGeneral;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroGeneralRepository;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaestroGeneralService {

    private final JpaMaestroGeneralRepository repository;
    private final LogAuditoriaAccionesService logAuditoriaAccionesService;

    // Obtener todos los registros
    public List<MaestroGeneralDTO> obtenerTodos() {
        return repository.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Buscar un registro por nEpsId, nItem y cCodigo
    public Optional<MaestroGeneralDTO> buscarPorEpsItemYCodigo(Integer epsId, Integer item, String codigo) {
        return repository.findByEpsIdAndItemAndCodigoAndEsEliminado(epsId, item, codigo, false)
                .map(this::convertirADTO);
    }

    public List<MaestroGeneralDTO> buscarPorEpsIdYCodigo(Integer nEpsId, String cCodigo) {
        return repository.findByEpsIdAndCodigoAndEsEliminado(nEpsId, cCodigo, false).stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    // Crear o guardar un registro
    public MaestroGeneralDTO guardar(MaestroGeneralDTO dto) {
        // Validar que los campos esenciales no sean null ni vacíos
        if (dto.codigo() == null || dto.codigo().trim().isEmpty()) {
            throw new MaestroGeneralException("El campo 'codigo' no puede ser null ni vacío.");
        }
        if (dto.epsId() == null) {
            throw new MaestroGeneralException("El campo 'epsId' no puede ser null.");
        }
        if (dto.item() == null) {
            throw new MaestroGeneralException("El campo 'item' no puede ser null.");
        }

        MaestroGeneral maestroGeneral = convertirAEntidad(dto);
        maestroGeneral.setFechaCreacion(LocalDateTime.now());
        maestroGeneral.setEsEliminado(false); // Por defecto, el registro está activo

        return convertirADTO(repository.save(maestroGeneral));
    }

    public MaestroGeneralDTO actualizarCampos(Integer epsId, Integer item, String codigo, MaestroGeneralDTO dto) {
        Optional<MaestroGeneral> optionalMaestro = repository.findByEpsIdAndItemAndCodigoAndEsEliminado(epsId, item,
                codigo, false);
        if (optionalMaestro.isPresent()) {
            MaestroGeneral maestro = optionalMaestro.get();
            String descripcion = maestro.getDescripcion();
            MaestroGeneral snapshotAntes = new MaestroGeneral();
            snapshotAntes.setValor(maestro.getValor());
            snapshotAntes.setValor2(maestro.getValor2());
            snapshotAntes.setDescripcion(maestro.getDescripcion());

            // Actualizamos solo los campos que no son null
            if (dto.valor() != null)
                maestro.setValor(dto.valor());
            if (dto.valor2() != null)
                maestro.setValor2(dto.valor2());
            if (dto.descripcion() != null)
                maestro.setDescripcion(dto.descripcion());
            if (dto.tipoDato() != null)
                maestro.setTipoDato(dto.tipoDato());
            if (dto.grupo() != null)
                maestro.setGrupo(dto.grupo());

            maestro.setFechaModificacion(LocalDateTime.now());
            maestro.setUsuarioModificaId(dto.usuarioModificaId());

             MaestroGeneral maestroActualizado = repository.save(maestro);

            MaestroGeneral snapshotDespues = new MaestroGeneral();
            snapshotDespues.setValor(maestro.getValor());
            snapshotDespues.setValor2(maestro.getValor2());
            snapshotDespues.setDescripcion(maestro.getDescripcion());

            String valorAnteriorJson = LogAuditoriaJson.extraerCamposComoJson(snapshotAntes, List.of("valor", "valor2", "descripcion"));
            String valorNuevoJson = LogAuditoriaJson.extraerCamposComoJson(snapshotDespues, List.of("valor", "valor2", "descripcion"));

            logAuditoriaAccionesService.registrarAuditoriaConTipoMaestro(
                    Constantes.MODULO_PARAMETROSEPS,
                    Constantes.ACCION_ACTUALIZACION,
                    "Modificación de " + descripcion,
                    "",
                    valorNuevoJson,
                    valorAnteriorJson);

            return convertirADTO(maestroActualizado);

        } else {
            throw new MaestroGeneralException(
                    "Registro no encontrado con nEpsId: " + epsId + ", nItem: " + item + " y cCodigo: " + codigo);
        }
    }

    // Eliminar un registro (eliminación lógica)
    public void eliminarPorEpsItemYCodigo(Integer epsId, Integer item, String codigo) {
        Optional<MaestroGeneral> optionalMaestro = repository.findByEpsIdAndItemAndCodigoAndEsEliminado(epsId, item,
                codigo, false);
        if (optionalMaestro.isPresent()) {
            MaestroGeneral maestro = optionalMaestro.get();
            maestro.setEsEliminado(true); // Cambiamos el estado a "eliminado" (true o 1).
            maestro.setFechaModificacion(LocalDateTime.now());
            repository.save(maestro);
        } else {
            throw new MaestroGeneralException(
                    "Registro no encontrado con nEpsId: " + epsId + ", nItem: " + item + " y cCodigo: " + codigo);
        }
    }

    // Métodos de conversión entre entidad y DTO
    private MaestroGeneralDTO convertirADTO(MaestroGeneral entidad) {
        return new MaestroGeneralDTO(
                entidad.getId(),
                entidad.getEpsId(),
                entidad.getItem(),
                entidad.getCodigo(),
                entidad.getValor(),
                entidad.getValor2(),
                entidad.getDescripcion(),
                entidad.getTipoDato(),
                entidad.getGrupo(),
                entidad.getEsEliminado(),
                entidad.getFechaCreacion(),
                entidad.getFechaModificacion(),
                entidad.getUsuarioRegistraId(),
                entidad.getUsuarioModificaId());
    }

    private MaestroGeneral convertirAEntidad(MaestroGeneralDTO dto) {
        MaestroGeneral entidad = new MaestroGeneral();
        entidad.setId(dto.id());
        entidad.setEpsId(dto.epsId());
        entidad.setItem(dto.item());
        entidad.setCodigo(dto.codigo());
        entidad.setValor(dto.valor());
        entidad.setValor2(dto.valor2());
        entidad.setDescripcion(dto.descripcion());
        entidad.setTipoDato(dto.tipoDato());
        entidad.setGrupo(dto.grupo());
        entidad.setEsEliminado(dto.esEliminado());
        entidad.setFechaCreacion(dto.fechaCreacion());
        entidad.setFechaModificacion(dto.fechaModificacion());
        entidad.setUsuarioRegistraId(dto.usuarioRegistraId());
        entidad.setUsuarioModificaId(dto.usuarioModificaId());
        return entidad;
    }
}