package org.core.otass.infrastructure.persistence.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.ObtenerCodigoListadoDTO;
import org.core.otass.application.dto.UsuarioListadoDTO;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.transaction.Transactional;

public interface JpaUsuarioRepository
        extends JpaRepository<UsuarioEntity, Integer>, JpaSpecificationExecutor<UsuarioEntity> {


    Optional<UsuarioEntity> findByEmailAndEsEliminadoFalse(String email);

    @Query("""
            SELECT new org.core.otass.application.dto.UsuarioListadoDTO(


             usu.id as usuarioId,
             CONCAT(usu.nombre, ' ', usu.apellidoPaterno) as nombresCompletos,
             usu.epsId as epsId,
             usu.departamentoId as departamentoId,
             usu.email as email,
             usu.accesoMobil as accesoMobil,
             usu.nombreUsuario as nombreUsuario,
             usu.nombre as nombre,
             usu.apellidoPaterno as apellidoPaterno,
             usu.apellidoMaterno as apellidoMaterno,
             usu.esEliminado as estado
            )
            FROM UsuarioEntity usu
            WHERE usu.esEliminado = false
            AND (:nombreusuario IS NULL OR usu.nombreUsuario = :nombreusuario)
            AND (:contrasenia IS NULL OR usu.password = :contrasenia)
            """)
    List<UsuarioListadoDTO> obtenerUsuario(@Param("nombreusuario") String nombreusuario,
            @Param("contrasenia") String contrasenia);

    @Query("""
                SELECT new org.core.otass.application.dto.UsuarioListadoDTO(
                    usu.id as usuarioId,
                    CONCAT(usu.nombre, ' ', usu.apellidoPaterno) as nombresCompletos,
                    usu.epsId as epsId,
                    usu.departamentoId as departamentoId,
                    usu.email as email,
                    usu.accesoMobil as accesoMobil,
                    usu.nombreUsuario as nombreUsuario,
                    usu.nombre as nombre,
                    usu.apellidoPaterno as apellidoPaterno,
                    usu.apellidoMaterno as apellidoMaterno,
                    usu.cuadrillaId as cuadrillaId,
                    usu.esEliminado as estado
                )
                FROM UsuarioEntity usu
                WHERE usu.epsId = :epsId
                AND (:usuarioNombre = '' OR LOWER(usu.nombreUsuario) LIKE LOWER(CONCAT('%', :usuarioNombre, '%')))
                AND (:nombre = '' OR LOWER(usu.nombre) LIKE LOWER(CONCAT('%', :nombre, '%')))
                AND (:apellidoPaterno = '' OR LOWER(usu.apellidoPaterno) LIKE LOWER( CONCAT('%', :apellidoPaterno, '%') ))
                AND (:apellidoMaterno = '' OR LOWER(usu.apellidoMaterno) LIKE LOWER(CONCAT('%', :apellidoMaterno, '%')))
                AND (:correo = '' OR LOWER(usu.email) LIKE LOWER(CONCAT('%', :correo, '%')))
                AND (:estado IS NULL OR usu.esEliminado = :estado)
            """)
    Page<UsuarioListadoDTO> listarUsuario(
            @Param("epsId") Integer epsId,
            @Param("usuarioNombre") String usuarioNombre,
            @Param("nombre") String nombre,
            @Param("apellidoPaterno") String apellidoPaterno,
            @Param("apellidoMaterno") String apellidoMaterno,
            @Param("correo") String correo,
            @Param("estado") Boolean estado,
            Pageable pageable);

    @Query("""
            SELECT new org.core.otass.application.dto.UsuarioListadoDTO(


             usu.id as usuarioId,
             CONCAT(usu.nombre, ' ', usu.apellidoPaterno) as nombresCompletos,
             usu.epsId as epsId,
             usu.departamentoId as departamentoId,
             usu.email as email,
             usu.accesoMobil as accesoMobil,
             usu.nombreUsuario as nombreUsuario,
             usu.nombre as nombre,
             usu.apellidoPaterno as apellidoPaterno,
             usu.apellidoMaterno as apellidoMaterno,
             usu.esEliminado as estado
            )
            FROM UsuarioEntity usu
            WHERE usu.esEliminado = false
            AND (:epsId IS NULL OR usu.epsId = :epsId)
             AND (
                :nombre IS NULL
                OR LOWER(usu.nombreUsuario) LIKE LOWER(CONCAT('%', :nombre, '%'))
                OR LOWER(usu.nombre) LIKE LOWER(CONCAT('%', :nombre, '%'))
                )
            """)
    List<UsuarioListadoDTO> listarUsuarioCorreo(@Param("epsId") Integer epsId,
            @Param("nombre") String nombre);

    @Query("""
            SELECT new org.core.otass.application.dto.UsuarioListadoDTO(
                usu.id as usuarioId,
                CONCAT(usu.nombre, ' ', usu.apellidoPaterno) as nombresCompletos,
                usu.epsId as epsId,
                usu.departamentoId as departamentoId,
                usu.email as email,
                usu.accesoMobil as accesoMobil,
                usu.nombreUsuario as nombreUsuario,
                usu.nombre as nombre,
                usu.apellidoPaterno as apellidoPaterno
            )
            FROM UsuarioEntity usu
            WHERE usu.esEliminado = false
            AND (:email IS NULL OR usu.email = :email)
            """)
    List<UsuarioListadoDTO> buscarUsuarioPorCorreo(@Param("email") String email);

    @Query("""
            SELECT new org.core.otass.application.dto.ObtenerCodigoListadoDTO(
                usu.id,
                CONCAT(usu.nombre, ' ', usu.apellidoPaterno),
                usu.codigoRecuperacion,
                usu.epsId
            )
            FROM UsuarioEntity usu
            WHERE usu.esEliminado = false
            AND (:email IS NULL OR usu.email = :email)
            AND (:codigoVerificacion IS NULL OR usu.codigoRecuperacion = :codigoVerificacion)
            AND usu.fechaEnvioCodigo >= :inicioDia
            AND usu.fechaEnvioCodigo < :finDia
            """)
    List<ObtenerCodigoListadoDTO> obtenerCodigoVerificacion(
            @Param("email") String email,
            @Param("codigoVerificacion") Integer codigoVerificacion,
            @Param("inicioDia") LocalDateTime inicioDia,
            @Param("finDia") LocalDateTime finDia);

    @Modifying
    @Transactional
    @Query("""
                UPDATE UsuarioEntity u
                SET u.codigoRecuperacion = :codigoVerificacion,
                    u.fechaEnvioCodigo = CURRENT_TIMESTAMP
                WHERE u.esEliminado = false AND (:email IS NULL OR u.email = :email)
            """)
    int enviarcodigoverificacion(@Param("email") String email,
            @Param("codigoVerificacion") int codigoVerificacion);

    @Modifying
    @Transactional
    @Query("""
                UPDATE UsuarioEntity u
                SET u.password = :contrasenia,
                    u.email= :correo,
                    u.fechaModificacionContrasenia = CURRENT_TIMESTAMP
                WHERE u.esEliminado = false AND u.id= :codigo AND :nombre IS NOT NULL
            """)
    int enviarContraseniaCorreo(@Param("codigo") int codigo,
            @Param("correo") String correo,
            @Param("contrasenia") String contrasenia,
            @Param("nombre") String nombre);

    @Modifying
    @Transactional
    @Query("""
                UPDATE UsuarioEntity u
                SET u.password = :contrasenia,
                    u.fechaModificacionContrasenia = CURRENT_TIMESTAMP
                WHERE u.esEliminado = false AND (:email IS NULL OR u.email = :email)
                AND (:codigoVerificacion IS NULL OR u.codigoRecuperacion = :codigoVerificacion)
            """)
    int cambiarcontrasenia(@Param("email") String email,
            @Param("codigoVerificacion") int codigoVerificacion,
            @Param("contrasenia") String contrasenia);

    Optional<UsuarioEntity> findByNombreUsuarioAndEsEliminadoFalse(String nombreUsuario);

    @Query("""
                SELECT new org.core.otass.application.dto.UsuarioListadoDTO(
                    usu.id as usuarioId,
                    CONCAT(usu.nombre, ' ', usu.apellidoPaterno) as nombresCompletos,
                    usu.epsId as epsId,
                    usu.departamentoId as departamentoId,
                    usu.email as email,
                    usu.accesoMobil as accesoMobil,
                    usu.nombreUsuario as nombreUsuario,
                    usu.nombre as nombre,
                    usu.apellidoPaterno as apellidoPaterno
                )
                FROM UsuarioEntity usu
                WHERE usu.esEliminado = false
                AND (:nombreusuario IS NULL OR usu.nombreUsuario = :nombreusuario)
            """)
    List<UsuarioListadoDTO> obtenerUsuarioDTOPorNombre(@Param("nombreusuario") String nombreusuario);

    @Query("""
            SELECT COUNT(usu.id) AS cantidadUsuarios
            FROM UsuarioEntity usu
            WHERE  (:nombre IS NULL OR LOWER(usu.nombre) =  LOWER(:nombre))
            AND  (:apellidoPaterno IS NULL OR LOWER(usu.apellidoPaterno) = LOWER(:apellidoPaterno))
            AND  (:apellidoMaterno IS NULL OR LOWER(usu.apellidoMaterno) = LOWER(:apellidoMaterno))
            AND  (:correo IS NULL OR LOWER(usu.email) = LOWER(:correo))
            AND   usu.esEliminado = false
            """)
    long ValidarNombreUsuario(
            @Param("nombre") String nombre,
            @Param("apellidoPaterno") String apellidoPaterno,
            @Param("apellidoMaterno") String apellidoMaterno,
            @Param("correo") String correo);

    @Query("""
              SELECT COUNT(usu.id) AS cantidadUsuarios
              FROM UsuarioEntity usu
            WHERE (:correo IS NULL OR LOWER(usu.email) = LOWER(:correo))
             AND (:usuario IS NULL OR usu.id != :usuario)
              AND usu.esEliminado = false
              """)
    long buscarUsuarioInicial(@Param("correo") String correo, @Param("usuario") Integer usuario);

    @Query("""
                SELECT usu FROM UsuarioEntity usu
                WHERE usu.esEliminado = false
                AND (:epsId IS NULL OR usu.id = :epsId)
            """)
    Optional<UsuarioEntity> obtenerUsuarioPorEpsIdActivo(@Param("epsId") Integer epsId);

    @Query("SELECT u.nombreUsuario FROM UsuarioEntity u WHERE u.nombreUsuario LIKE CONCAT(:baseUsuario, '%')")
    List<String> findUsuariosSimilares(@Param("baseUsuario") String baseUsuario);

    @Query("""
                SELECT COUNT(usu.id) AS cantidadUsuarios
                FROM UsuarioEntity usu
                WHERE (:nombre IS NULL OR LOWER(usu.nombre) = LOWER(:nombre))
                AND (:apellidoPaterno IS NULL OR LOWER(usu.apellidoPaterno) = LOWER(:apellidoPaterno))
                AND (:apellidoMaterno IS NULL OR LOWER(usu.apellidoMaterno) = LOWER(:apellidoMaterno))
                AND (usu.id != :usuarioId OR :usuarioId IS NULL)
            """)
    long ValidarNombreUsuarioRep(
            @Param("nombre") String nombre,
            @Param("apellidoPaterno") String apellidoPaterno,
            @Param("apellidoMaterno") String apellidoMaterno,
            @Param("usuarioId") Integer usuarioId);

    List<UsuarioEntity> findByNombreUsuarioStartingWith(String baseUsuario);

    @Query("SELECT MAX(CAST(SUBSTRING(u.nombreUsuario, LENGTH(:baseUsuario) + 1) AS int)) " +
            "FROM UsuarioEntity u WHERE u.nombreUsuario LIKE CONCAT(:baseUsuario, '%') " +
            "AND u.nombreUsuario <> :baseUsuario")
    Integer findMaxNumeroSufijo(@Param("baseUsuario") String baseUsuario);

    @Query("""
                SELECT u.epsId FROM UsuarioEntity u
                WHERE u.id = :idUsuario AND u.esEliminado = false
            """)
    Optional<Integer> obtenerEpsIdPorUsuarioId(@Param("idUsuario") Integer idUsuario);

    @Query("""
                SELECT new org.core.otass.application.dto.UsuarioListadoDTO(
                    usu.id as usuarioId,
                    usu.nombre as nombre,
                    usu.apellidoPaterno as apellidoPaterno,
                    usu.apellidoMaterno as apellidoMaterno
                )
                FROM UsuarioEntity usu
                WHERE usu.epsId = :epsId
            """)
    List<UsuarioListadoDTO> obtenerUsuariosDatosBasicos(
            @Param("epsId") Integer epsId);

    Optional<UsuarioEntity> findById(Integer usuarioId);

    @Query("""
                SELECT
                usu.tokenFcm
                FROM UsuarioEntity usu
                WHERE usu.epsId = :epsId
                AND usu.email = :email
            """)
    String obtenerTokenFcm(@Param("epsId") Integer epsId, @Param("email") String email);

    @Modifying
    @Transactional
    @Query("""
                UPDATE UsuarioEntity usu
                SET usu.tokenFcm = :tokenFcm
                WHERE usu.epsId = :epsId
                AND usu.id = :id
            """)
    int actualizarTokenFcm(@Param("epsId") Integer epsId, @Param("id") Integer id,
            @Param("tokenFcm") String tokenFcm);

}
