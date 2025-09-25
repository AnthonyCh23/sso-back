package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.inventario.InventarioDTO;
import org.core.otass.application.dto.inventario.MaterialStockDTO;
import org.core.otass.infrastructure.persistence.entity.StockEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface JpaStockRepository extends JpaRepository<StockEntity, Integer> {
    Optional<StockEntity> findByMaterial_IdAndAlmacen_Id(Integer materialId, Integer almacenId);

    @Query("""
        SELECT new org.core.otass.application.dto.inventario.InventarioDTO(
            s.material.eps.id,
            s.almacen.id,
            s.material.tipoMaterial,
            s.material.nombre,
            s.material.codigo,
            s.cantidad,
            s.material.stockMinimo,
            s.material.unidadMedida.nombre,
            s.material.precioPromedio,
            CASE 
                WHEN s.cantidad <= s.material.stockMinimo THEN 'Fuera de Stock'
                ELSE 'Stock Normal'
            END
        )
        FROM StockEntity s
        WHERE s.almacen.esEliminado = false
        AND s.material.eps.id = :epsId
        AND s.almacen.id = :almacenId
    """)
    Page<InventarioDTO> listarInventario(Integer epsId, Integer almacenId, Pageable pageable);

    List<StockEntity> findByAlmacen_Id(Integer almacenId);
    
    @Query("""
        SELECT new org.core.otass.application.dto.inventario.MaterialStockDTO(
            s.almacen.id,
            s.almacen.nombre,
            s.material.codigo,
            s.material.nombre,
            s.material.unidadMedida.nombre,
            s.cantidad
        )
        FROM StockEntity s
        WHERE s.material.codigo = :codigo
        AND s.almacen.esEliminado = false
        AND s.material.eps.id = :epsId
    """)
    List<MaterialStockDTO> listarStockPorCodigoMaterial(Integer epsId, String codigo);

}
