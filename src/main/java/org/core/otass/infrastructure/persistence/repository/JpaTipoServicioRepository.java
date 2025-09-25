package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.ListaTipoServicioDTO;
import org.core.otass.application.dto.TipoServicioCnFormuDTO;
import org.core.otass.application.dto.TipoServicioListadoDTO;
import org.core.otass.application.dto.TipoServicioResponseDTO;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JpaTipoServicioRepository extends JpaRepository<TipoServicioEntity, Integer> {


    Optional<TipoServicioEntity> findByCodigo(String codigo);

    @Query("""
            SELECT new org.core.otass.application.dto.ListaTipoServicioDTO(
                tServ.id,
                tServ.nombre,
                tServ.descripcion,
                tCuadrilla.nombre,
                tServ.formato,
                formu.id,
                tServ.codigo
            )
            FROM TipoServicioEntity tServ
            JOIN tServ.epsEntity eps
            JOIN tServ.tipoCuadrilla tCuadrilla
            JOIN tServ.formulario formu
            WHERE eps.id = :epsId
            AND tServ.esEliminado = false
                """)
    List<ListaTipoServicioDTO> listadoTipoServicioEps(@Param("epsId") Integer epsId);

    @Query("""
            SELECT new org.core.otass.application.dto.TipoServicioListadoDTO(
                tServ.id,
                tServ.nombre,
                tServ.codigo,
                tServ.descripcion,
                tServ.fechaCreacion,
                tCuadrilla.nombre,
                tServ.formato,
                formu.titulo
            )
            FROM TipoServicioEntity tServ
             JOIN tServ.epsEntity eps
                JOIN tServ.tipoCuadrilla tCuadrilla
                LEFT JOIN tServ.formulario formu
                WHERE eps.id = :epsId
                AND tServ.esEliminado = false
                AND (:tipoCuadrillaId IS NULL OR tCuadrilla.id = :tipoCuadrillaId)
                AND (:formulario IS NULL OR formu.id = :formulario)
            """)
    Page<TipoServicioListadoDTO> tipoServicioListadoPaginado(
            @Param("epsId") Integer epsId, @Param("tipoCuadrillaId") Integer tipoCuadrillaId,
            @Param("formulario") Integer formulario, Pageable pageable);

     @Query("""
            SELECT new org.core.otass.application.dto.TipoServicioCnFormuDTO(
                tServ.id,
                tServ.nombre,
                tServ.codigo,
                tServ.descripcion,
                tCuadrilla.nombre
            )
            FROM TipoServicioEntity tServ
            JOIN tServ.epsEntity eps
            JOIN tServ.tipoCuadrilla tCuadrilla
            JOIN tServ.formulario formu
            WHERE eps.id = :epsId
            AND formu.id = :idFormu
            AND tServ.esEliminado = false
                """)
    List<TipoServicioCnFormuDTO> lstTipoServicioCnFormu(@Param("epsId") Integer epsId,
    @Param("idFormu") Integer idFormu);


    @Query("""
            SELECT new org.core.otass.application.dto.TipoServicioCnFormuDTO(
                tServ.id,
                tServ.nombre,
                tServ.codigo,
                tServ.descripcion,
                tCuadrilla.nombre
            )
            FROM TipoServicioEntity tServ
            JOIN tServ.epsEntity eps
            JOIN tServ.tipoCuadrilla tCuadrilla
            LEFT JOIN tServ.formulario formu
            WHERE eps.id = :epsId
            AND formu.id is null
            AND tServ.esEliminado = false
                """)
    List<TipoServicioCnFormuDTO> lstTipoServicioSinFormu(@Param("epsId") Integer epsId);
    

    @Query("SELECT MAX(CAST(SUBSTRING(t.codigo, 2, 3) AS integer)) FROM TipoServicioEntity t")
    Integer obtenerUltimoNumeroCodigo();

    @Query("""
        SELECT new org.core.otass.application.dto.TipoServicioResponseDTO(
            tServ.id,
            eps.id,
            tServ.nombre,
            tServ.codigo,
            tServ.descripcion,
            tCuadrilla.id,
            tServ.formato,
            (CASE  
                WHEN tServ.formato = '01' THEN 'Formato1'
                WHEN tServ.formato = '06' THEN 'Anexo6'
            END),
            formu.id,
            tServ.esEliminado,
            tServ.fechaCreacion,
            tServ.fechaModificacion
        )
        FROM TipoServicioEntity tServ
        JOIN tServ.epsEntity eps
        JOIN tServ.tipoCuadrilla tCuadrilla
        LEFT JOIN tServ.formulario formu
        WHERE eps.id = :epsId
        AND tServ.esEliminado = false
        AND (:tipoCuadrillaId IS NULL OR tCuadrilla.id = :tipoCuadrillaId)
        AND (:formulario IS NULL OR formu.id = :formulario)
        AND (:codigo IS NULL OR tServ.codigo = :codigo)
    """)
    Page<TipoServicioResponseDTO> buscarTipoServiciosOpcionalPaginado(
        @Param("epsId") Integer epsId,
        @Param("tipoCuadrillaId") Integer tipoCuadrillaId,
        @Param("formulario") Integer formulario,
        @Param("codigo") String codigo,
        Pageable pageable
    );
}
