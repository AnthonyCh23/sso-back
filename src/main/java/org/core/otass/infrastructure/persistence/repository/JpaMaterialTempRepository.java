package org.core.otass.infrastructure.persistence.repository;

import java.util.List;

import org.core.otass.infrastructure.persistence.entity.MaterialTempEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import jakarta.transaction.Transactional;

@Transactional
public interface  JpaMaterialTempRepository extends JpaRepository<MaterialTempEntity, Integer> {
    MaterialTempEntity findByIdBien(String idBien);

    @Query("SELECT m FROM MaterialTempEntity m " +
           "WHERE m.esEliminado = false AND " +
           "CONCAT(COALESCE(m.tipoFami,''), COALESCE(m.grupo,''), COALESCE(m.subGrupo,''), COALESCE(m.secBien,'')) " +
           "LIKE CONCAT(:filter, '%')")
    List<MaterialTempEntity> searchByConcatFields(String filter);
    
}
