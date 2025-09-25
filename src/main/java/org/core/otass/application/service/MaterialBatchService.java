package org.core.otass.application.service;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialTempEntity;
import org.core.otass.infrastructure.persistence.entity.SincronizacionEntity;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialTempRepository;
import org.core.otass.infrastructure.persistence.repository.JpaSincronizacionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialBatchService {

    private final JpaSincronizacionRepository sincronizacionRepository;
    private final JpaMaterialTempRepository materialTempRepository;
    private final JpaMaterialRepository jpaMaterialRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean procesarBatch(List<MaterialTempEntity> tempBatch,
                                 List<MaterialEntity> materialBatch,
                                 SincronizacionEntity job,
                                 int procesados,
                                 int total) {
        try {
            materialTempRepository.saveAll(tempBatch);
            jpaMaterialRepository.saveAll(materialBatch);

            job.setProcesados(procesados);
            job.setPorcentaje((procesados * 100.0) / total);
            sincronizacionRepository.save(job);

            return true;
        } catch (Exception e) {
            log.error("Job {}: error al procesar batch (registros {} - {}): {}",
                      job.getId(), procesados - materialBatch.size() + 1, procesados, e.getMessage(), e);
            // rollback solo de este batch, NO de toda la sincronización
            return false;
        }
    }
}
