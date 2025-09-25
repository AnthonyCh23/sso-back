package org.core.otass.infrastructure.persistence.repository;

import org.core.otass.application.dto.EpsDTO;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

public interface JpaEpsRepository extends JpaRepository<EpsEntity, Integer> {
    @Query("""
        SELECT new org.core.otass.application.dto.EpsDTO(
            eps.id as id,
            eps.nombre as nombre,
            eps.codigo as codigo,
            eps.sigla as sigla,
            eps.logo as logo
        )
        FROM  EpsEntity eps
            """)
    List<EpsDTO> obtenerEps();


    @Query("""
        SELECT new org.core.otass.application.dto.EpsDTO(
            eps.id as id,
            eps.nombre as nombre,
            eps.codigo as codigo,
            eps.sigla as sigla,
            eps.logo as logo
        )
        FROM  EpsEntity eps
        where eps.codigo = :codigo
            """)
    Optional<EpsDTO> findByCodigo(@Param("codigo") String codigo);
    
    @Query("""
        SELECT new org.core.otass.application.dto.EpsDTO(
            eps.id as id,
            eps.nombre,
            eps.codigo,
            eps.sigla,
            eps.logo,
            eps.logoMini,
            eps.imagen,
            eps.esEliminado,
            eps.representante,
            eps.direccionFiscal,
            eps.direccionComercial,
            eps.telefono,
            eps.website,
            eps.email,
            eps.paleta
        )
        FROM EpsEntity eps
        WHERE (eps.codigo LIKE CONCAT('%', :codigo, '%') OR :codigo IS NULL)
        AND (eps.nombre LIKE CONCAT('%', :nombre, '%') OR :nombre IS NULL)
        AND (eps.sigla LIKE CONCAT('%', :sigla, '%') OR :sigla IS NULL)
        AND (eps.esEliminado = :estado OR :estado IS NULL)
            """)
    Page<EpsDTO> obtenerEpsFiltrado(
        @Param("codigo") String codigo,
        @Param("nombre") String nombre,
        @Param("sigla") String sigla,
        @Param("estado") Boolean estado,
        Pageable pageable
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE EpsEntity eps
        SET eps.codigo = :codigo,
        eps.nombre = :nombre,
        eps.sigla = :sigla,
        eps.logo = :logo,
        eps.logoMini = :logoMini,
        eps.imagen = :imagen,
        eps.esEliminado = :esEliminado,
        eps.representante = :representante,
        eps.direccionFiscal = :direccionFiscal,
        eps.direccionComercial = :direccionComercial,
        eps.telefono = :telefono,
        eps.website = :website,
        eps.email = :email,
        eps.paleta = :paleta,
        eps.usuarioModificaId = :usuario,
        eps.fechaModificacion = CURRENT_TIMESTAMP
        WHERE eps.id = :epsId
            """)
    Integer actualizarDatosEps(
        @Param("epsId") Integer epsId,
        @Param("nombre") String nombre,
        @Param("codigo") String codigo,
        @Param("sigla") String sigla,
        @Param("logo") String logo,
        @Param("logoMini") String logoMini,
        @Param("imagen") String imagen,
        @Param("esEliminado") Boolean esEliminado,
        @Param("usuario") Integer usuario,
        @Param("representante") String representante,
        @Param("direccionFiscal") String direccionFiscal,
        @Param("direccionComercial") String direccionComercial,
        @Param("telefono") String telefono,
        @Param("website") String website,
        @Param("email") String email,
        @Param("paleta") String paleta
    );

    @Transactional
    @Modifying
    @Query("""
        UPDATE EpsEntity eps
        SET eps.esEliminado = true,
        eps.usuarioModificaId = :usuarioId,
        eps.fechaModificacion = CURRENT_TIMESTAMP
        WHERE eps.id = :epsId
            """)
    Integer eliminarEps(
        @Param("epsId") Integer epsId,
        @Param("usuarioId") Integer usuarioId
    );

    @Query("""
        SELECT COALESCE(MAX(eps.id), 0) + 1
        FROM EpsEntity eps
            """)
    Integer obtenerUltimoId();

    Optional<EpsEntity> findById(Integer id);

    @Query("""
        SELECT 1
        FROM EpsEntity e
        WHERE e.esEliminado = false
        AND (TRIM(LOWER(e.nombre)) = LOWER(:nombre))
        AND (:id IS NULL OR e.id != :id)
    """)
    List<Integer> existsEps(
        @Param("nombre") String nombre,
        @Param("id") Integer id
    );

    @Query("""
        SELECT 1
        FROM EpsEntity e
        WHERE (TRIM(LOWER(e.codigo)) = LOWER(:codigo))
        AND (:id IS NULL OR e.id != :id)
    """)
    List<Integer> existeEpsCodigo(
        @Param("codigo") String codigo,
        @Param("id") Integer id
    );
}