package org.core.otass.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.MaestroEstadoDTO;
import org.core.otass.application.dto.MaestroEstadoResponseDTO;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JpaMaestroEstadoRepository extends JpaRepository<MaestroEstadoEntity, Integer> {

    Optional<MaestroEstadoEntity> findByIdAndEsEliminadoFalse(Integer id);

    Optional<MaestroEstadoEntity> findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(String codigo,
        String identificador, Integer epsId);


    @Query("""
        SELECT new org.core.otass.application.dto.MaestroEstadoDTO(
            me.id as id,
            me.nombre as nombre,
            me.codigo as codigo,
            me.descripcion as descripcion,
            me.color as color
        )
        FROM MaestroEstadoEntity me
        WHERE me.epsId = :epsId
        AND me.identificador = :identificador
        AND me.esEliminado = false
            """)
    List<MaestroEstadoDTO> findByEpsIdAndIdentificadorAndEsEliminadoFalse(
        @Param("epsId") Integer epsId, @Param("identificador") String identificador);

    @Query("""
        SELECT new org.core.otass.application.dto.MaestroEstadoDTO(
            me.id as id,
            me.nombre as nombre,
            me.codigo as codigo,
            me.descripcion as descripcion,
            me.color as color
        )
        FROM MaestroEstadoEntity me
        WHERE me.epsId = :epsId
        AND me.identificador = :identificador
        AND me.esEliminado = false
        AND me.esHabilitaReasignacion = true
            """)
    List<MaestroEstadoDTO> findByEpsIdAndIdentificadorAndEsEliminadoFalseAndbHabilitaReasignacion(
        @Param("epsId") Integer epsId, @Param("identificador") String identificador);    

    @Query("""
        SELECT 
            me.nombre
        FROM MaestroEstadoEntity me
        WHERE me.id = :id
            """)
    String obtenerNombreEstadoPorId(@Param("id") Integer id);

    @Query("""
    SELECT new org.core.otass.application.dto.MaestroEstadoDTO(
        me.id,
        me.nombre,
        me.codigo,
        me.descripcion,
        me.color
    )
    FROM MaestroEstadoEntity me
    WHERE me.esEliminado = false
      AND (:epsId IS NULL OR me.epsId = :epsId)
      AND (:identificador IS NULL OR me.identificador = :identificador)
      AND (:codigo IS NULL OR me.codigo = :codigo)
        """)
        List<MaestroEstadoDTO> buscarEstadosOpcional(
            @Param("epsId") Integer epsId,
            @Param("identificador") String identificador,
            @Param("codigo") String codigo
        );

    @Query("""
        SELECT new org.core.otass.application.dto.MaestroEstadoResponseDTO(
            me.id,
            me.epsId,
            me.nombre,
            me.codigo,
            me.descripcion,
            me.color,
            me.sonido,
            me.esHabilitaReasignacion,
            me.identificador,
            me.esEliminado,
            me.fechaCreacion,
            me.fechaModificacion
        )
        FROM MaestroEstadoEntity me
        WHERE  (:epsId IS NULL OR me.epsId = :epsId)
        AND (:identificador IS NULL OR me.identificador = :identificador)
        AND (:codigo IS NULL OR me.codigo = :codigo)
    """)
    Page<MaestroEstadoResponseDTO> buscarEstadosOpcionalPaginado(
        @Param("epsId") Integer epsId,
        @Param("identificador") String identificador,
        @Param("codigo") String codigo,
        org.springframework.data.domain.Pageable pageable
    );

    @Query("""
        SELECT me FROM MaestroEstadoEntity me
        WHERE me.epsId = :epsId
          AND me.identificador = :identificador
          AND me.codigo IN ('0001', '0002') 
          AND me.esEliminado = false
    """)
    List<MaestroEstadoEntity> obtenerEstadosLeyenda(@Param("epsId") Integer epsId, @Param("identificador") String identificador);


}
