package org.core.otass.application.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.core.otass.application.dto.EpsDTO;
import org.core.otass.application.dto.materiales.MaterialFoxDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.MaterialException;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialTempEntity;
import org.core.otass.infrastructure.persistence.entity.SincronizacionEntity;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialTempRepository;
import org.core.otass.infrastructure.persistence.repository.JpaSincronizacionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class SincronizacionAsyncService {

    private final JpaSincronizacionRepository sincronizacionRepository;
    private final JpaMaterialTempRepository materialTempRepository;
    private final RestTemplate restTemplate;
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaEpsRepository jpaEpsRepository;
    private final JpaMaterialRepository jpaMaterialRepository;
    private final MaterialBatchService batchService;

    @Value("${url.datos.materiales.aln}")
    private String urlDatosMaterialesAln;

    private static final int MAX_MENSAJE_LENGTH = 500;

    public List<MaterialFoxDTO> obtenerMateriales() {
        try {
            log.info("Llamando API de materiales en {}", urlDatosMaterialesAln);
            MaterialFoxDTO[] response = restTemplate.getForObject(urlDatosMaterialesAln, MaterialFoxDTO[].class);
            log.info("Respuesta recibida de la API de materiales: {} registros", 
                    response != null ? response.length : 0);
            return response != null ? Arrays.asList(response) : List.of();
        } catch (Exception e) {
            log.error("Error al obtener materiales desde API {}: {}", urlDatosMaterialesAln, e.getMessage(), e);
            return List.of(); // o podrías relanzar la excepción si quieres que el job quede en ERROR
        }
    }

    /**
     * Sincroniza una lista de materiales recibidos desde el API externo.
     */
    @Transactional
    public void sincronizarMateriales(List<MaterialFoxDTO> materialesDto, SincronizacionEntity job) {
        int total = materialesDto.size();
        int procesados = 0;
        int batchSize = 100;

        log.info("Job {}: iniciando sincronización de {} materiales", job.getId(), total);

        List<MaterialTempEntity> tempBatch = new ArrayList<>();
        List<MaterialEntity> materialBatch = new ArrayList<>();

        int lotesExitosos = 0;
        int lotesFallidos = 0;

        for (MaterialFoxDTO dto : materialesDto) {
            try {
                tempBatch.add(obtenerOActualizarMaterialTemp(dto));
                materialBatch.add(obtenerOActualizarMaterial(dto));
                procesados++;

                if (procesados % batchSize == 0 || procesados == total) {
                    boolean exito = batchService.procesarBatch(tempBatch, materialBatch, job, procesados, total);
                    if (exito) {
                        lotesExitosos++;
                    } else {
                        lotesFallidos++;
                    }
                    tempBatch.clear();
                    materialBatch.clear();
                    log.info("Job {}: procesados {}/{} ({}%)",
                            job.getId(), procesados, total, job.getPorcentaje());
                }
            } catch (Exception e) {
                log.error("Job {}: error procesando material {} → {}", job.getId(), dto.getIdBien(), e.getMessage(), e);
            }
        }

        log.info("Job {}: finalizó sincronización de materiales (Lotes exitosos: {}, fallidos: {})",
                job.getId(), lotesExitosos, lotesFallidos);

        if (lotesFallidos > 0) {
            job.setMensaje(String.format("Finalizado con %d lotes fallidos. Ver logs.", lotesFallidos));
        }
    }

    private MaterialTempEntity obtenerOActualizarMaterialTemp(MaterialFoxDTO dto) {
        MaterialTempEntity entity = materialTempRepository.findByIdBien(dto.getIdBien());
        if (entity == null) {
            return toEntity(dto);
        }
        updateEntityFromDto(dto, entity);
        return entity;
    }

    private MaterialEntity obtenerOActualizarMaterial(MaterialFoxDTO dto) {
        String codigoMaterial = dto.getTipoFami() + dto.getGrupo() + dto.getSubGrupo() + dto.getSecBien();
        Integer epsId = jpaEpsRepository.findByCodigo(Constantes.CODIGO_EPS_ALN)
            .orElseThrow(() -> new MaterialException("No se encontró EPS con código: " + Constantes.CODIGO_EPS_ALN))
            .getId();

        return jpaMaterialRepository.findByCodigoAndEps_Id(codigoMaterial, epsId)
            .map(material -> {
                updateMaterialEntityFromDto(dto, material);
                return material;
            })
            .orElseGet(() -> toMaterialEntity(dto));
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void sincronizarDesdeApiAsync(Integer jobId) {
        log.info("Iniciando sincronización asíncrona para jobId={}", jobId);
        SincronizacionEntity job = sincronizacionRepository.findById(jobId)
                .orElseThrow(() -> new MaterialException("Job no encontrado: " + jobId));

        try {
            job.setEstado("EN_PROCESO");
            sincronizacionRepository.save(job);
            log.info("Job {} marcado como EN_PROCESO", jobId);

            List<MaterialFoxDTO> materiales = obtenerMateriales();
            log.info("Job {}: obtenidos {} materiales", jobId, materiales.size());

            job.setTotalRegistros(materiales.size());
            job.setProcesados(0);
            job.setPorcentaje(0.0);
            sincronizacionRepository.save(job);

            log.info("Job {}: iniciando sincronizarMateriales", jobId);
            sincronizarMateriales(materiales, job);
            log.info("Job {}: finalizó sincronizarMateriales", jobId);

            job.setEstado("COMPLETADO");
            job.setMensaje("Sincronización finalizada con éxito");
            job.setFechaFin(LocalDateTime.now());
            log.info("Job {} COMPLETADO con éxito", jobId);

        } catch (Exception e) {
            log.error("Error durante la sincronización del job {}: ", jobId, e);
            job.setEstado("ERROR");
            job.setMensaje(safeMensaje("Fallo en sincronización: " + e.getMessage()));
            job.setFechaFin(LocalDateTime.now());
        }

        sincronizacionRepository.save(job);
    }
    
    public MaterialTempEntity toEntity(MaterialFoxDTO dto) {
        if (dto == null) return null;

        MaterialTempEntity entity = new MaterialTempEntity();
        entity.setIdBien(dto.getIdBien());
        entity.setTipoFami(dto.getTipoFami());
        entity.setGrupo(dto.getGrupo());
        entity.setSubGrupo(dto.getSubGrupo());
        entity.setSecBien(dto.getSecBien());
        entity.setIdTipStock(dto.getIdTipStock());
        entity.setIdTipoMat(dto.getIdTipoMat());
        entity.setDescMat(dto.getDescMat());
        entity.setUniMed(dto.getUniMed());
        entity.setEspecifica(dto.getEspecifica());
        entity.setPrecMerc(dto.getPrecMerc());
        entity.setPrecMercd(dto.getPrecMercd());
        entity.setFeUlPreMe(dto.getFeUlPreMe());
        entity.setFechaAct(dto.getFechaAct());
        entity.setClaseAbc(dto.getClaseAbc());
        entity.setEstado(dto.getEstado());
        entity.setUsrCod(dto.getUsrCod());
        entity.setCodAnter(dto.getCodAnter());
        entity.setFecCrea(dto.getFecCrea());
        entity.setPrecMercAcm(dto.getPrecMercAcm());
        entity.setFecUltMov(dto.getFecUltMov());
        entity.setOriCompra(dto.getOriCompra());
        entity.setSerie(dto.getSerie());
        entity.setPrecVent(dto.getPrecVent());
        entity.setReqSerie(dto.getReqSerie());
        entity.setPrefijo1(dto.getPrefijo1());
        entity.setPrefijo2(dto.getPrefijo2());
        entity.setPrefijo3(dto.getPrefijo3());
        entity.setPrefijo4(dto.getPrefijo4());
        entity.setImpCarg(dto.getImpCarg());
        entity.setImpCarS(dto.getImpCarS());
        entity.setIndOferta(dto.getIndOferta());
        entity.setPorVene(dto.getPorVene());
        entity.setPorVenc(dto.getPorVenc());
        entity.setCodPaso(dto.getCodPaso());
        entity.setPorMargen(dto.getPorMargen());
        entity.setPorDescto(dto.getPorDescto());
        entity.setIActivo(dto.getIActivo());
        entity.setCosServ(dto.getCosServ());
        entity.setReqServ(dto.getReqServ());
        entity.setMarUti(dto.getMarUti());
        entity.setIndProd(dto.getIndProd());
        entity.setPack(dto.getPack());
        entity.setSunatTtmt(dto.getSunatTtmt());
        entity.setCodSbn(dto.getCodSbn());
        entity.setCodCubso(dto.getCodCubso());
        entity.setCtaCtble(dto.getCtaCtble());
        entity.setSaldo(dto.getSaldo());
        entity.setConPer(dto.getConPer());
        entity.setFechaCreacion(LocalDateTime.now());

        return entity;
    }

    public MaterialEntity toMaterialEntity(MaterialFoxDTO dto) {
        if (dto == null) return null;

        MaterialEntity entity = new MaterialEntity();
        String codigo = dto.getTipoFami() + dto.getGrupo() + dto.getSubGrupo() + dto.getSecBien();
        entity.setCodigo(codigo);
        entity.setFamilia(dto.getTipoFami().trim());
        entity.setGrupoBien(dto.getGrupo().trim());
        entity.setSubGrupo(dto.getSubGrupo().trim());
        entity.setSecuencia(dto.getSecBien().trim());
        entity.setNombre(dto.getDescMat() != null ? dto.getDescMat().trim() : "");
        entity.setDescripcion(dto.getEspecifica() != null ? dto.getEspecifica().trim() : null);
        EpsDTO eps = jpaEpsRepository.findByCodigo(Constantes.CODIGO_EPS_ALN)
                .orElseThrow(() -> new MaterialException("No se encontró EPS con código: " + Constantes.CODIGO_EPS_ALN));
        log.info("Asignando EPS con ID: {}", eps.getId());
        entity.setEps(new EpsEntity(eps.getId()));
        MaestroTipoEntity unidadMedida = jpaMaestroTipoRepository.findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(eps.getId(), dto.getUniMed().trim(), Constantes.IDENTIFICADOR_MAESTROTIPO_UNIDAD_MEDIDA)
                .orElse(null);
        entity.setUnidadMedida(unidadMedida);
        entity.setTipoMaterial(dto.getIdTipoMat() != null ? dto.getIdTipoMat().trim() : null);
        entity.setPrecioPromedio(dto.getPrecMerc());
        entity.setEsActivo(true);
        entity.setFechaCreacion(LocalDateTime.now());

        return entity;
    }

    public void updateEntityFromDto(MaterialFoxDTO dto, MaterialTempEntity entity) {
        if (dto == null || entity == null) return;

        // No actualizamos el idBien (PK)
        entity.setTipoFami(dto.getTipoFami());
        entity.setGrupo(dto.getGrupo());
        entity.setSubGrupo(dto.getSubGrupo());
        entity.setSecBien(dto.getSecBien());
        entity.setIdTipStock(dto.getIdTipStock());
        entity.setIdTipoMat(dto.getIdTipoMat());
        entity.setDescMat(dto.getDescMat());
        entity.setUniMed(dto.getUniMed());
        entity.setEspecifica(dto.getEspecifica());
        entity.setPrecMerc(dto.getPrecMerc());
        entity.setPrecMercd(dto.getPrecMercd());
        entity.setFeUlPreMe(dto.getFeUlPreMe());
        entity.setFechaAct(dto.getFechaAct());
        entity.setClaseAbc(dto.getClaseAbc());
        entity.setEstado(dto.getEstado());
        entity.setUsrCod(dto.getUsrCod());
        entity.setCodAnter(dto.getCodAnter());
        entity.setFecCrea(dto.getFecCrea());
        entity.setPrecMercAcm(dto.getPrecMercAcm());
        entity.setFecUltMov(dto.getFecUltMov());
        entity.setOriCompra(dto.getOriCompra());
        entity.setSerie(dto.getSerie());
        entity.setPrecVent(dto.getPrecVent());
        entity.setReqSerie(dto.getReqSerie());
        entity.setPrefijo1(dto.getPrefijo1());
        entity.setPrefijo2(dto.getPrefijo2());
        entity.setPrefijo3(dto.getPrefijo3());
        entity.setPrefijo4(dto.getPrefijo4());
        entity.setImpCarg(dto.getImpCarg());
        entity.setImpCarS(dto.getImpCarS());
        entity.setIndOferta(dto.getIndOferta());
        entity.setPorVene(dto.getPorVene());
        entity.setPorVenc(dto.getPorVenc());
        entity.setCodPaso(dto.getCodPaso());
        entity.setPorMargen(dto.getPorMargen());
        entity.setPorDescto(dto.getPorDescto());
        entity.setIActivo(dto.getIActivo());
        entity.setCosServ(dto.getCosServ());
        entity.setReqServ(dto.getReqServ());
        entity.setMarUti(dto.getMarUti());
        entity.setIndProd(dto.getIndProd());
        entity.setPack(dto.getPack());
        entity.setSunatTtmt(dto.getSunatTtmt());
        entity.setCodSbn(dto.getCodSbn());
        entity.setCodCubso(dto.getCodCubso());
        entity.setCtaCtble(dto.getCtaCtble());
        entity.setSaldo(dto.getSaldo());
        entity.setConPer(dto.getConPer());

        if (entity.getMaterialId() != null) {
            entity.setFechaModificacion(LocalDateTime.now());
        }
    }

    public void updateMaterialEntityFromDto(MaterialFoxDTO dto, MaterialEntity entity) {
        if (dto == null || entity == null) return;

        String codigo = dto.getTipoFami() + dto.getGrupo() + dto.getSubGrupo() + dto.getSecBien();
        entity.setCodigo(codigo);
        entity.setFamilia(dto.getTipoFami().trim());
        entity.setGrupoBien(dto.getGrupo().trim());
        entity.setSubGrupo(dto.getSubGrupo().trim());
        entity.setSecuencia(dto.getSecBien().trim());
        entity.setNombre(dto.getDescMat() != null ? dto.getDescMat().trim() : "");
        entity.setDescripcion(dto.getEspecifica() != null ? dto.getEspecifica().trim() : null);
        MaestroTipoEntity unidadMedida = jpaMaestroTipoRepository.findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(entity.getEps().getId(), dto.getUniMed().trim(), Constantes.IDENTIFICADOR_MAESTROTIPO_UNIDAD_MEDIDA)
                .orElse(null);
        entity.setUnidadMedida(unidadMedida);
        entity.setTipoMaterial(dto.getIdTipoMat() != null ? dto.getIdTipoMat().trim() : null);
        entity.setPrecioPromedio(dto.getPrecMerc());

        entity.setFechaModificacion(LocalDateTime.now());
    }

    private String safeMensaje(String mensaje) {
        if (mensaje == null) return null;
        return mensaje.length() > MAX_MENSAJE_LENGTH
            ? mensaje.substring(0, MAX_MENSAJE_LENGTH)
            : mensaje;
    }
}
