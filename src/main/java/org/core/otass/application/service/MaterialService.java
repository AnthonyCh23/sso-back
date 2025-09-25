package org.core.otass.application.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import org.core.otass.application.dto.materiales.MaterialDTO;
import org.core.otass.application.dto.materiales.MaterialRequestDTO;
import org.core.otass.application.dto.materiales.MaterialResponseDTO;
import org.core.otass.application.dto.materiales.MaterialTempDTO;
import org.core.otass.application.dto.materiales.MaterialTempResponseDTO;
import org.core.otass.application.dto.materiales.UltimoMovimientoDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.MaterialException;
import org.core.otass.domain.model.MaestroGeneral;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialTempEntity;
import org.core.otass.infrastructure.persistence.entity.SincronizacionEntity;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroGeneralRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialMovimientoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialTempRepository;
import org.core.otass.infrastructure.persistence.repository.JpaSincronizacionRepository;
import org.core.otass.infrastructure.persistence.specification.MaterialSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final JpaMaterialTempRepository materialTempRepository;
    private final JpaSincronizacionRepository sincronizacionRepository;
    private final SincronizacionAsyncService asyncService;
    private final JpaEpsRepository jpaEpsRepository;
    private final JpaMaterialRepository jpaMaterialRepository;
    private final JpaMaterialMovimientoRepository jpaMaterialMovimientoRepository;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final LogAuditoriaAccionesService auditoriaService;
    private final JpaMaestroGeneralRepository jpaMaestroGeneralRepository;

    private static final String MSG_EPS_ID = " en EPS ID: ";

    /**
     * Inicia un job de sincronización y retorna el ID
     */
    public Integer iniciarSincronizacion(Integer usuarioId) {
        // Validar si ya existe un proceso en ejecución
        if (sincronizacionRepository.existsByUsuarioIdAndFechaFinIsNull(usuarioId)) {
            throw new MaterialException("Ya existe un proceso de sincronización en ejecución para este usuario");
        }

        // Registrar el inicio de sincronización
        SincronizacionEntity job = new SincronizacionEntity();
        job.setTipo("MATERIALES");
        job.setEstado("PENDIENTE");
        job.setUsuarioId(usuarioId);
        job.setFechaInicio(LocalDateTime.now());

        sincronizacionRepository.save(job);

        // Ejecutar en background
        asyncService.sincronizarDesdeApiAsync(job.getId());

        return job.getId();
    }

    public Page<MaterialTempDTO> listarMateriales(Integer pagina, Integer tamanioPagina) {
        Pageable pageable = PageRequest.of(
            pagina != null ? pagina - 1 : 0,
            tamanioPagina != null ? tamanioPagina : 10
        );
        Page<MaterialTempEntity> materialPage = materialTempRepository.findAll(pageable);
        return materialPage.map(this::toDto);
    }

    public MaterialTempDTO toDto(MaterialTempEntity entity) {
        if (entity == null) return null;
        MaterialTempDTO dto = new MaterialTempDTO();
        dto.setIdBien(entity.getIdBien().trim());
        dto.setTipoFami(entity.getTipoFami().trim());
        dto.setGrupo(entity.getGrupo().trim());
        dto.setSubGrupo(entity.getSubGrupo().trim());
        dto.setSecBien(entity.getSecBien().trim());
        dto.setIdTipStock(entity.getIdTipStock().trim());
        dto.setIdTipoMat(entity.getIdTipoMat().trim());
        dto.setDescMat(entity.getDescMat().trim());
        dto.setUniMed(entity.getUniMed().trim());
        dto.setEspecifica(entity.getEspecifica().trim());
        dto.setPrecMerc(entity.getPrecMerc());
        dto.setPrecMercd(entity.getPrecMercd());
        dto.setFeUlPreMe(entity.getFeUlPreMe());
        dto.setFechaAct(entity.getFechaAct());
        dto.setClaseAbc(entity.getClaseAbc().trim());
        dto.setEstado(entity.getEstado().trim());
        dto.setUsrCod(entity.getUsrCod().trim());
        dto.setCodAnter(entity.getCodAnter().trim());
        dto.setFecCrea(entity.getFecCrea());
        dto.setPrecMercAcm(entity.getPrecMercAcm());
        dto.setFecUltMov(entity.getFecUltMov());
        dto.setOriCompra(entity.getOriCompra().trim());
        dto.setSerie(entity.getSerie().trim());
        dto.setPrecVent(entity.getPrecVent());
        dto.setReqSerie(entity.getReqSerie().trim());
        dto.setPrefijo1(entity.getPrefijo1().trim());
        dto.setPrefijo2(entity.getPrefijo2().trim());
        dto.setPrefijo3(entity.getPrefijo3().trim());
        dto.setPrefijo4(entity.getPrefijo4().trim());
        dto.setImpCarg(entity.getImpCarg().trim());
        dto.setImpCarS(entity.getImpCarS().trim());
        dto.setIndOferta(entity.getIndOferta().trim());
        dto.setPorVene(entity.getPorVene());
        dto.setPorVenc(entity.getPorVenc());
        dto.setCodPaso(entity.getCodPaso().trim());
        dto.setPorMargen(entity.getPorMargen());
        dto.setPorDescto(entity.getPorDescto());
        dto.setIActivo(entity.getIActivo().trim());
        dto.setCosServ(entity.getCosServ());
        dto.setReqServ(entity.getReqServ().trim());
        dto.setMarUti(entity.getMarUti());
        dto.setIndProd(entity.getIndProd());
        dto.setPack(entity.getPack().trim());
        dto.setSunatTtmt(entity.getSunatTtmt().trim());
        dto.setCodSbn(entity.getCodSbn().trim());
        dto.setCodCubso(entity.getCodCubso().trim());
        dto.setCtaCtble(entity.getCtaCtble().trim());
        dto.setSaldo(entity.getSaldo());
        dto.setConPer(entity.getConPer());
        return dto;
    }
    
    public List<MaterialTempResponseDTO> searchByCodigo(String codigo) {
        List<MaterialTempEntity> entities = materialTempRepository.searchByConcatFields(codigo);
        return entities.stream()
                .map(m -> new MaterialTempResponseDTO(
                        m.getIdBien(),
                        m.getDescMat()!=null?m.getDescMat().trim():"",
                        m.getEspecifica(),
                        m.getGrupo(),
                        m.getIdTipoMat(),
                        m.getUniMed()!=null?m.getUniMed().trim():""
                ))
                .toList();
    }
    
    public MaterialResponseDTO registrar(MaterialRequestDTO dto) {
        MaterialEntity entity = toEntity(dto);
        // Validar que no exista el código en la misma EPS
        if (jpaMaterialRepository.existsByCodigoAndEpsId(entity.getCodigo(), dto.getEpsId())) {
            throw new MaterialException("Ya existe un material con código: " + entity.getCodigo());
        }
        MaterialEntity saved = jpaMaterialRepository.save(entity);
        
        // Registrar auditoría de creación de orden de mantenimiento
        String regdOrdn = "Registro de material";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_ALMACEN_ITINERANTE,
                Constantes.ACCION_CREACION,
                regdOrdn + " N° " + saved.getCodigo(),
                regdOrdn + " N° " + saved.getCodigo(),
                "",
                "");

        return toResponseDTO(saved);
    }

    public MaterialEntity toEntity(MaterialRequestDTO dto) {
        EpsEntity epsEntity = jpaEpsRepository.findById(dto.getEpsId())
                .orElseThrow(() -> new MaterialException("No se encontró Eps con id : " + dto.getEpsId()));
        MaterialEntity entity = new MaterialEntity();
        entity.setEps(epsEntity);
        String codigo = dto.getFamilia().toUpperCase() + dto.getGrupoBien() + dto.getSubGrupo() + dto.getSecuencia();
        entity.setCodigo(codigo);
        entity.setFamilia(dto.getFamilia().toUpperCase());
        entity.setGrupoBien(dto.getGrupoBien());
        entity.setSubGrupo(dto.getSubGrupo());
        entity.setSecuencia(dto.getSecuencia());
        entity.setNombre(dto.getNombre().trim());
        entity.setDescripcion(dto.getDescripcion().trim());
        MaestroTipoEntity unidadMedida = jpaMaestroTipoRepository.findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(dto.getEpsId(), dto.getUnidadMedida().trim(), Constantes.IDENTIFICADOR_MAESTROTIPO_UNIDAD_MEDIDA)
                .orElseThrow(() -> new MaterialException("No se encontró Unidad de Medida con código: " + dto.getUnidadMedida().trim() + MSG_EPS_ID + dto.getEpsId()));
        entity.setUnidadMedida(unidadMedida);
        entity.setTipoMaterial(dto.getTipoMaterial());
        entity.setPrecioPromedio(dto.getPrecioPromedio() != null ? dto.getPrecioPromedio() : BigDecimal.ZERO);
        entity.setStockMinimo(dto.getStockMinimo() != null ? dto.getStockMinimo() : 0);
        entity.setEsActivo(Objects.requireNonNullElse(dto.getEsActivo(), true));
        entity.setFechaCreacion(LocalDateTime.now());
        entity.setCategoriaId(dto.getCategoriaId());
        entity.setMarca(dto.getMarca());
        return entity;
    }

    public MaterialResponseDTO toResponseDTO(MaterialEntity entity) {
        return new MaterialResponseDTO(
                entity.getId(),
                entity.getCodigo(),
                entity.getNombre()
        );
    }

    public List<UltimoMovimientoDTO> obtenerUltimosMovimientos(Integer epsId, Integer almacenId, String nombre) {
        return jpaMaterialMovimientoRepository.findUltimosMovimientosByNombre(epsId, almacenId, nombre);
    }

    public Page<MaterialDTO> listarPorEpsActivos(Integer epsId, String codigo, String tipoMaterial, Boolean activo,
                                             Integer pagina, Integer tamanioPagina) {
        Pageable pageable = PageRequest.of(
            pagina != null ? pagina - 1 : 0,
            tamanioPagina != null ? tamanioPagina : 10
        );
        Specification<MaterialEntity> spec = MaterialSpecification.filtrar(epsId, codigo, null, null, tipoMaterial, activo);
        Page<MaterialEntity> materialPage = jpaMaterialRepository.findAll(spec, pageable);
        return materialPage.map(this::toMaterialDTO);
    }

    public MaterialDTO toMaterialDTO(MaterialEntity entity) {
        return new MaterialDTO(
                entity.getId(),
                entity.getCodigo(),
                entity.getFamilia(),
                entity.getGrupoBien(),
                entity.getSubGrupo(),
                entity.getSecuencia(),
                entity.getNombre(),
                entity.getDescripcion(),
                entity.getUnidadMedida() != null ? entity.getUnidadMedida().getDescripcion() : null,
                entity.getUnidadMedida() != null ? entity.getUnidadMedida().getCodigo() : null,
                entity.getTipoMaterial(),
                entity.getPrecioPromedio(),
                entity.getStockMinimo(),
                entity.getEsActivo(),
                Boolean.TRUE.equals(entity.getEsActivo()) ? "Activo" : "Inactivo",
                entity.getCategoriaId(),
                entity.getMarca()
        );
    }

    public MaterialDTO buscarPorCodigoYEps(String codigo, Integer epsId) {
        MaterialEntity entity = jpaMaterialRepository.findByCodigoAndEps_Id(codigo, epsId)
                .orElseThrow(() -> new MaterialException("No se encontró material con código: " + codigo + MSG_EPS_ID + epsId));
        return toMaterialDTO(entity);
    }

    public List<MaterialDTO> buscarPorCodigoParcialYEps(String codigoParcial, Integer epsId, Integer familia) {
        String familiaCodigo = obtenerCodigoFamiliaMaterial(epsId, familia);

        var spec = MaterialSpecification.filtrar(epsId, codigoParcial, familiaCodigo, null, null, true);

        List<MaterialEntity> entities = jpaMaterialRepository.findAll(spec);

        return entities.stream().map(this::toMaterialDTO).toList();
    }

    public MaterialResponseDTO editar(MaterialRequestDTO dto) {
        MaterialEntity entity = jpaMaterialRepository.findByCodigoAndEps_Id(dto.getCodigo(), dto.getEpsId())
                .orElseThrow(() -> new MaterialException("No se encontró material con código: " + dto.getCodigo() + MSG_EPS_ID + dto.getEpsId()));
        
        // Registrar auditoría de edición de mantenimiento
        List<String> camposEditar = List.of("nombre", "descripcion", "tipoMaterial", "precioPromedio", "stockMinimo");
        String valoresAnteriores = LogAuditoriaJson.extraerCamposComoJson(entity, camposEditar);
        String valoresNuevos = LogAuditoriaJson.extraerCamposComoJson(dto, camposEditar);

        // Validar duplicidad de código en la misma EPS
        String codigo = dto.getFamilia().toUpperCase() + dto.getGrupoBien() + dto.getSubGrupo() + dto.getSecuencia();
        if (!entity.getCodigo().equals(codigo) &&
                jpaMaterialRepository.existsByCodigoAndEpsId(codigo, dto.getEpsId())) {
            throw new MaterialException("Ya existe un material con código: " + codigo);
        }

        // Actualizar campos
        entity.setCodigo(codigo);
        entity.setFamilia(dto.getFamilia().toUpperCase());
        entity.setGrupoBien(dto.getGrupoBien());
        entity.setSubGrupo(dto.getSubGrupo());
        entity.setSecuencia(dto.getSecuencia());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        MaestroTipoEntity unidadMedida = jpaMaestroTipoRepository.findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(dto.getEpsId(), dto.getUnidadMedida().trim(), Constantes.IDENTIFICADOR_MAESTROTIPO_UNIDAD_MEDIDA)
                .orElseThrow(() -> new MaterialException("No se encontró Unidad de Medida con código: " + dto.getUnidadMedida().trim() + MSG_EPS_ID + dto.getEpsId()));
        entity.setUnidadMedida(unidadMedida);
        entity.setTipoMaterial(dto.getTipoMaterial());
        entity.setPrecioPromedio(dto.getPrecioPromedio() != null ? dto.getPrecioPromedio() : BigDecimal.ZERO);
        entity.setStockMinimo(dto.getStockMinimo() != null ? dto.getStockMinimo() : 0);
        entity.setEsActivo(Objects.requireNonNullElse(dto.getEsActivo(), true));
        entity.setCategoriaId(dto.getCategoriaId());
        entity.setMarca(dto.getMarca());
        entity.setFechaModificacion(LocalDateTime.now());

        MaterialEntity saved = jpaMaterialRepository.save(entity);

        //Registrar auditoría de edición de materiales
        String editOrdn = "Edición de material de código N° ";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_ALMACEN_ITINERANTE,
                Constantes.ACCION_ACTUALIZACION,
                editOrdn + saved.getCodigo(),
                "", valoresNuevos,
                valoresAnteriores);

        return toResponseDTO(saved);
    }

    public List<MaterialResponseDTO> buscarPorNombreYEps(String nombre, Integer epsId, Integer familia) {
        String familiaCodigo = obtenerCodigoFamiliaMaterial(epsId, familia);
        var spec = MaterialSpecification.filtrar(epsId, null, familiaCodigo, nombre, null, true);
        List<MaterialEntity> entities = jpaMaterialRepository.findAll(spec);

        return entities.stream().map(this::toResponseDTO).toList();
    }

    private String obtenerCodigoFamiliaMaterial(Integer epsId, Integer familia) {
        if (familia == null) return null;
        MaestroGeneral maestroGeneral = jpaMaestroGeneralRepository
            .findByEpsIdAndItemAndCodigoAndEsEliminado(
                epsId,
                familia,
                Constantes.CODIGO_MAESTRO_GENERAL_TIPO_MATERIAL,
                false
            )
            .orElseThrow(() -> new MaterialException(
                "No se encontró Tipo de Material con código: " +
                Constantes.CODIGO_MAESTRO_GENERAL_TIPO_MATERIAL + MSG_EPS_ID + epsId
            ));
        return maestroGeneral.getValor();
    }
}