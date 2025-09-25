package org.core.otass.application.service;

import java.security.SecureRandom;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.core.otass.application.dto.CopiarAccesosRequestDTO;
import org.core.otass.application.dto.ObtenerCodigoListadoDTO;
import org.core.otass.application.dto.PerfilPorUsuarioDTO;
import org.core.otass.application.dto.RolPorUsuarioResponseDTO;
import org.core.otass.application.dto.UsuarioAccesoRequestDTO;
import org.core.otass.application.dto.UsuarioActualizarDTO;
import org.core.otass.application.dto.UsuarioEditarRequestDTO;
import org.core.otass.application.dto.UsuarioEliminarRequestDTO;
import org.core.otass.application.dto.UsuarioListadoDTO;
import org.core.otass.application.dto.UsuarioRegistroRequestDTO;
import org.core.otass.application.dto.UsuarioRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.domain.exception.UsuarioException;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioPorPerfilEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioRolEntity;
import org.core.otass.infrastructure.persistence.repository.JpaPerfilPorUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaRolPorUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final EmailService emailService;
    private final JpaUsuarioRepository jpaUsuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JpaPerfilPorUsuarioRepository jpaPerfilPorUsuarioRepository;
    private final JpaRolPorUsuarioRepository jpaRolPorUsuarioRepository;
    private final LogAuditoriaSeguridadService auditoriaService;

    public Optional<UsuarioEntity> obtenerUsuarioPorEpsIdActivo(Integer personaId) {
        return jpaUsuarioRepository.obtenerUsuarioPorEpsIdActivo(personaId);
    }

    public Page<UsuarioListadoDTO> listarUsuario(UsuarioRequestDTO requestDTO) {
        Pageable pageable = PageRequest.of(requestDTO.getPaginaActual() - 1, requestDTO.getItemsPorPagina());
        return jpaUsuarioRepository.listarUsuario(
            requestDTO.getEpsId(),
            requestDTO.getUsuarioNombre(), 
            requestDTO.getNombre(),
            requestDTO.getApellidoPaterno(), 
            requestDTO.getApellidoMaterno(), 
            requestDTO.getCorreo(),
            requestDTO.getEstado(),
            pageable
        );
    }

    public List<UsuarioListadoDTO> buscarUsuarioPorCorreo(String email) {
        return jpaUsuarioRepository.buscarUsuarioPorCorreo(email);
    }

    public int enviarcodigoverificacion(String email) {

        int resultado = 0;
        List<UsuarioListadoDTO> listaUsuarios = buscarUsuarioPorCorreo(email);

        SecureRandom secureRandom = new SecureRandom();
        int codigoVerificacion = secureRandom.nextInt(90000) + 10000;

        if (!listaUsuarios.isEmpty()) {
            UsuarioListadoDTO usuario = listaUsuarios.getFirst();
            resultado = jpaUsuarioRepository.enviarcodigoverificacion(email, codigoVerificacion);

            emailService.enviarcodigoverificacion(email, String.valueOf(codigoVerificacion), usuario.getEpsId(),
                    usuario.getNombresCompletos());
        }

        return resultado;
    }

    LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
    LocalDateTime finDia = inicioDia.plusDays(1);

    public List<ObtenerCodigoListadoDTO> obtenerCodigoVerificacion(String email, Integer codigoVerificacion) {
        log.info("Obteniendo código de verificación para el email: " + email + " y código: " + codigoVerificacion);
        log.info("Fecha inicio: " + inicioDia + ", Fecha fin: " + finDia);
        return jpaUsuarioRepository.obtenerCodigoVerificacion(email, codigoVerificacion, inicioDia, finDia);
    }

    public int cambiarcontrasenia(String email, int codigoVerificacion, String contrasenia) {
        contrasenia = passwordEncoder.encode(contrasenia);

        return jpaUsuarioRepository.cambiarcontrasenia(email, codigoVerificacion, contrasenia);
    }

    public long validarUsuario(UsuarioAccesoRequestDTO request) {

        long resultado = 200;

        long correosrepetidos = jpaUsuarioRepository.buscarUsuarioInicial(request.getCorreo(), request.getUsuario());
        if (correosrepetidos > 0) {

            throw new UsuarioException("Ya existe un usuario con el mismo Correo registrado.");
        }

        long usuariosrepetidos = jpaUsuarioRepository.ValidarNombreUsuarioRep(
            request.getNombre(),
            request.getApellidoPaterno(), 
            request.getApellidoMaterno(),
            request.getUsuario()
        );

        if (usuariosrepetidos > 0) {

            // Puedes lanzar una excepción personalizada si la tienes, o una estándar
            throw new UsuarioException("Ya existe un usuario con el mismo Nombre, Apellido Paterno y Apellido Materno registrado.");
        }

        return resultado;
    }

    public UsuarioActualizarDTO registrarUsuario(UsuarioRegistroRequestDTO request) {
        // Crear la entidad y asignar los valores
        String nombreUsuario = "";
        String primerNombre = obtenerPrimerNombre(request.getNombre());

        // El usuario es "nombre.apellido" en minúsculas y sin espacios
        String baseUsuario = (primerNombre + "." + request.getApellidoPaterno()).toLowerCase().replaceAll("\\s+", "");

        // Buscar cuántos usuarios ya existen con el mismo patrón baseUsuario o
        // baseUsuario + número
        List<UsuarioEntity> usuariosSimilares = jpaUsuarioRepository.findByNombreUsuarioStartingWith(baseUsuario);

        int maxNumero = 0;
        boolean baseExactaExiste = false;

        for (UsuarioEntity u : usuariosSimilares) {
            String nombreExistente = u.getNombreUsuario();

            if (nombreExistente.equals(baseUsuario)) {
                baseExactaExiste = true;
            } else {
                String sufijo = nombreExistente.substring(baseUsuario.length());
                if (sufijo.matches("\\d+")) {
                    int num = Integer.parseInt(sufijo);
                    maxNumero = Math.max(maxNumero, num);
                }
            }
        }

        nombreUsuario = baseExactaExiste ? baseUsuario + (maxNumero + 1) : baseUsuario;

        String contraseniaEncriptada = passwordEncoder.encode(request.getContrasenia());
        UsuarioEntity usuario = new UsuarioEntity();
        usuario.setDepartamentoId(request.getArea());
        usuario.setEpsId(request.getEpsId());
        usuario.setUsuarioRegistraId(request.getUsuarioReg());
        usuario.setNombre(request.getNombre());
        usuario.setApellidoPaterno(request.getApellidoPaterno());
        usuario.setApellidoMaterno(request.getApellidoMaterno());
        usuario.setCuadrillaId(request.getCuadrillaId());
        usuario.setDni(request.getDni());
        usuario.setEmail(request.getCorreo());
        usuario.setPassword(contraseniaEncriptada);
        usuario.setAccesoMobil(request.getAccesoMobil());
        usuario.setFechaModificacion(LocalDateTime.now());
        usuario.setUsuarioModificaId(request.getUsuarioReg());
        usuario.setIntentos(0);
        usuario.setCodigoRecuperacion("0");
        usuario.setEstaBloqueado(false);
        usuario.setEsEliminado(false);
        usuario.setFechaCreacion(LocalDateTime.now());
        usuario.setNombreUsuario(nombreUsuario);
        UsuarioEntity nuevoUsuario = jpaUsuarioRepository.save(usuario);

        // Registramos el usuario registrado en el log de auditoria.
        List<String> campos = List.of("id", Constantes.LABEL_EPSID, Constantes.LABEL_CUADRILLAID, 
            Constantes.LABEL_NOMBRE, Constantes.LABEL_APELLIDOPATERNO, Constantes.LABEL_APELLIDOMATERNO, 
            Constantes.LABEL_DNI, Constantes.LABEL_EMAIL, Constantes.LABEL_NOMBREUSUARIO);
        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(nuevoUsuario, campos);

        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_USUARIOS, 
            Constantes.ACCION_SEG_CREACION, 
            "Creación de Usuario: " + nuevoUsuario.getNombreUsuario(), 
            "", 
            valorNuevo, 
            ""
        );

        // 2. Enviar correo de registro
        emailService.enviarcorreoRegistro(request.getCorreo(), request.getNombre(), nombreUsuario,
                request.getContrasenia(), request.getUrlValidacion(),
                request.getEmpresaNombre(),request.getColorEmpresa(),request.getEmpresaImagen());

        return convertToDto(usuario);

    }

    // Función auxiliar para obtener primer nombre
    public String obtenerPrimerNombre(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isEmpty()) {
            return "";
        }
        String nombresinEsp = nombreCompleto.trim().split("\\s+")[0];

        String temp = Normalizer.normalize(nombresinEsp, Normalizer.Form.NFD);
        // Quitar los diacríticos (tildes)
        temp = temp.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        // Reemplazar ñ y Ñ por n
        temp = temp.replace("ñ", "n").replace("Ñ", "n");
        // Pasar a minúsculas y eliminar espacios al inicio y fin
        temp = temp.toLowerCase().trim();

        return temp;
    }

    public List<UsuarioListadoDTO> listarUsuarioCorreo(Integer epsId, String nombre) {
        return jpaUsuarioRepository.listarUsuarioCorreo(epsId, nombre);
    }

    public int enviarContraseniaCorreo(int codigo, String correo, String contrasenia, String nombre) {
        // 1. Recuperamos el usuario
        UsuarioEntity usuario = jpaUsuarioRepository.findById(codigo)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario"));
        
        // 2. Guardar el código en BD
        String contraseniaEncriptada = passwordEncoder.encode(contrasenia);
        int resultado = jpaUsuarioRepository.enviarContraseniaCorreo(codigo, correo, contraseniaEncriptada, nombre);

        // 3. Enviar correo
        emailService.enviarcontraseniacorreo(correo, contrasenia, usuario.getNombre(),nombre,usuario.getEpsId());

        // 4. Registramos en el log de auditoria
        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_USUARIOS, 
            Constantes.ACCION_SEG_CONFIGURACION, 
            "Cambio de contraseña al usuario: " + usuario.getNombreUsuario(), 
            "Se mandó la nueva contraseña al correo: " + correo, 
            "", 
            ""
        );

        return resultado;
    }

    public UsuarioActualizarDTO editarUsuario(UsuarioEditarRequestDTO requestEd) {

        UsuarioEntity usuarioEdit = jpaUsuarioRepository.findById(requestEd.getUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con ID: " + requestEd.getUsuarioId()));

        String nombreUsuario = generarNombreUsuarioUnico(requestEd.getNombre(), requestEd.getApellidoPaterno(),
                requestEd.getNombreUsuarioIni());

        // Campos a recuperar para auditoria
        List<String> campos = List.of("id", Constantes.LABEL_EPSID, Constantes.LABEL_CUADRILLAID, Constantes.LABEL_NOMBRE, 
            Constantes.LABEL_APELLIDOPATERNO, Constantes.LABEL_APELLIDOMATERNO, Constantes.LABEL_DNI, Constantes.LABEL_EMAIL, 
            Constantes.LABEL_NOMBREUSUARIO);
        
        // Obtenemos los valores anteriores a la edicion
        String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(usuarioEdit, campos);

        // Actualizar campos
        usuarioEdit.setNombre(requestEd.getNombre());
        usuarioEdit.setApellidoPaterno(requestEd.getApellidoPaterno());
        usuarioEdit.setApellidoMaterno(requestEd.getApellidoMaterno());
        usuarioEdit.setCuadrillaId(requestEd.getCuadrillaId());
        usuarioEdit.setEmail(requestEd.getCorreo());
        usuarioEdit.setEsEliminado(requestEd.getEstado());
        usuarioEdit.setFechaModificacion(LocalDateTime.now());
        usuarioEdit.setUsuarioModificaId(requestEd.getUsuarioMod());
        usuarioEdit.setNombreUsuario(nombreUsuario);
        UsuarioEntity usuarioEditado = jpaUsuarioRepository.save(usuarioEdit);

        // Obtenemos los nuevos valores
        String valorNuevo = LogAuditoriaJson.extraerCamposComoJson(usuarioEditado, campos);

        // Registramos en el log de auditoria
        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_USUARIOS, 
            Constantes.ACCION_SEG_ACTUALIZACION, 
            "Modificación de Usuario: " + usuarioEditado.getNombreUsuario(), 
            "", 
            valorNuevo, 
            valorAnterior
        );

        // 2. Enviar correo de registro
        if (!requestEd.getNombreUsuarioIni().equals(nombreUsuario)) {
            emailService.enviarcorreoEditar(requestEd.getCorreo(), requestEd.getNombre(), nombreUsuario,
                    requestEd.getUrlValidacion(),requestEd.getEmpresaNombre(),requestEd.getColorEmpresa(),requestEd.getEmpresaImagen() );
        }
        return convertToDto(usuarioEdit);
    }

    private UsuarioActualizarDTO convertToDto(UsuarioEntity entity) {
        UsuarioActualizarDTO dto = new UsuarioActualizarDTO();
        dto.setNombreUsuario(entity.getNombreUsuario());
        return dto;
    }

    private String generarNombreUsuarioUnico(String nombre, String apellidoPaterno, String nombreUsuarioIni) {
        String primerNombre = obtenerPrimerNombre(nombre);
        String baseUsuario = (primerNombre + "." + apellidoPaterno).toLowerCase().replaceAll("\\s+", "");
        String nombreSinNumero = nombreUsuarioIni.replaceAll("\\d+$", "");

        if (nombreSinNumero.equals(baseUsuario)) {
            return nombreUsuarioIni;
        }

        List<String> usuariosSimilares = jpaUsuarioRepository.findUsuariosSimilares(baseUsuario);

        int maxSufijo = 0;

        for (String usuario : usuariosSimilares) {
            if (usuario.equals(baseUsuario)) {
                maxSufijo = Math.max(maxSufijo, 1); // el base ya existe
            } else if (usuario.startsWith(baseUsuario)) {
                String sufijo = usuario.substring(baseUsuario.length());
                if (sufijo.matches("\\d+")) {
                    int num = Integer.parseInt(sufijo);
                    maxSufijo = Math.max(maxSufijo, num);
                }
            }
        }

        return maxSufijo == 0 ? baseUsuario : baseUsuario + (maxSufijo + 1);
    }

    public UsuarioEntity grabarEntidad(UsuarioEntity usuario) {
        return jpaUsuarioRepository.save(usuario);
    }

    public UsuarioActualizarDTO eliminarUsuario(UsuarioEliminarRequestDTO requestEl) {

        UsuarioActualizarDTO response = new UsuarioActualizarDTO();
        try {
            UsuarioEntity usuarioElim = jpaUsuarioRepository.findById(requestEl.getUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con ID: " + requestEl.getUsuarioId()));
            
            // Campos a recuperar para auditoria
            List<String> campos = List.of("id", Constantes.LABEL_EPSID, Constantes.LABEL_CUADRILLAID, Constantes.LABEL_NOMBRE,
                Constantes.LABEL_APELLIDOPATERNO, Constantes.LABEL_APELLIDOMATERNO, Constantes.LABEL_DNI, Constantes.LABEL_EMAIL, 
                Constantes.LABEL_NOMBREUSUARIO);
            String valorAnterior = LogAuditoriaJson.extraerCamposComoJson(usuarioElim, campos);
            auditoriaService.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_USUARIOS, 
                Constantes.ACCION_SEG_ELIMINACION, 
                "Eliminación de Usuario: " + usuarioElim.getNombreUsuario(), 
                "", 
                "", 
                valorAnterior
            );

            usuarioElim.setFechaModificacion(LocalDateTime.now());
            usuarioElim.setUsuarioModificaId(requestEl.getUsuarioMod());
            usuarioElim.setEsEliminado(requestEl.getEsEliminado());
            jpaUsuarioRepository.save(usuarioElim);

            response.setSuccess(true);
            response.setMessage("Usuario eliminado correctamente");
        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error al eliminar usuario: " + e.getMessage());
            log.error("Error procesando actualización: " + e.getMessage(), e);
        }

        return response;
    }

    public UsuarioActualizarDTO asociarAccesos(CopiarAccesosRequestDTO requestAso) {

        // Obtenemos los usuarios
        UsuarioEntity usuario = jpaUsuarioRepository.findById(requestAso.getUsuarioId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario ID: " + requestAso.getUsuarioId()));

        UsuarioEntity usuarioCopia = jpaUsuarioRepository.findById(requestAso.getUsuarioCopiarId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario a copiar ID: " + requestAso.getUsuarioCopiarId()));

        UsuarioActualizarDTO response = new UsuarioActualizarDTO();

        try {

            List<RolPorUsuarioResponseDTO> lstRolesUsuario = jpaRolPorUsuarioRepository.obtenerRolesPorUsuario(
                requestAso.getUsuarioId(),
                requestAso.getSistemaId(), 
                requestAso.getEpsId()
            );

            for (RolPorUsuarioResponseDTO RolEntradaUsu : lstRolesUsuario) {
                    jpaRolPorUsuarioRepository.actualizarEstadoAsociacionRolPorUsaurio(
                        RolEntradaUsu.getUsuarioId(),
                        requestAso.getUsuarioRegistroId(), 
                        RolEntradaUsu.getSistemaId(), 
                        requestAso.getEpsId()
                    );
                
            }

            List<RolPorUsuarioResponseDTO> lstRolesUsuarioCopiar = jpaRolPorUsuarioRepository.obtenerRolesPorUsuario(
                requestAso.getUsuarioCopiarId(),
                requestAso.getSistemaId(), 
                requestAso.getEpsId()
            );

            if (!lstRolesUsuarioCopiar.isEmpty()) {
                for (RolPorUsuarioResponseDTO rolEntrada : lstRolesUsuarioCopiar) {
                    if (Boolean.TRUE.equals(rolEntrada.getChecked())) {
                        UsuarioRolEntity rolPorUsuario = new UsuarioRolEntity();
                        rolPorUsuario.setUsuarioId(requestAso.getUsuarioId());
                        rolPorUsuario.setRolId(rolEntrada.getId());
                        rolPorUsuario.setNActivo(rolEntrada.getActivo());
                        rolPorUsuario.setUsuarioRegistraId(requestAso.getUsuarioRegistroId());
                        rolPorUsuario.setUsuarioModificaId(requestAso.getUsuarioRegistroId());
                        rolPorUsuario.setFechaCreacion(LocalDateTime.now());
                        rolPorUsuario.setFechaModificacion(LocalDateTime.now());
                        rolPorUsuario.setSistemaId(requestAso.getSistemaId());
                        rolPorUsuario.setEsEliminado(false);
                        rolPorUsuario.setEpsId(requestAso.getEpsId());
                        jpaRolPorUsuarioRepository.save(rolPorUsuario);
                    }
                }
            }

            List<PerfilPorUsuarioDTO> lstPerfilUsuarioCopiar = jpaPerfilPorUsuarioRepository.obtenerListaPerfilPorUsuario(
                requestAso.getUsuarioCopiarId(),
                requestAso.getSistemaId(), 
                requestAso.getEpsId()
            );

            List<PerfilPorUsuarioDTO> lstPerfilUsuario = jpaPerfilPorUsuarioRepository.obtenerListaPerfilPorUsuario(
                requestAso.getUsuarioId(),
                requestAso.getSistemaId(), 
                requestAso.getEpsId()
            );

            if (!lstPerfilUsuario.isEmpty()) {
            
                jpaPerfilPorUsuarioRepository.actualizarAsociacionPerfilPorUsuario(
                    requestAso.getEpsId(),
                    requestAso.getUsuarioId(),
                    requestAso.getUsuarioRegistroId(),
                    requestAso.getSistemaId()
                
                );
                for (PerfilPorUsuarioDTO perfilEntrada : lstPerfilUsuarioCopiar) {
                
                if (Boolean.TRUE.equals(perfilEntrada.getChecked())) {
                UsuarioPorPerfilEntity usuarioPorPerfilEntity = new UsuarioPorPerfilEntity();
                usuarioPorPerfilEntity.setPerfilId(perfilEntrada.getId());
                usuarioPorPerfilEntity.setUsuarioId(requestAso.getUsuarioId());
                usuarioPorPerfilEntity.setSistemaId(requestAso.getSistemaId());
                usuarioPorPerfilEntity.setUsuarioRegistraId(requestAso.getUsuarioRegistroId());
                usuarioPorPerfilEntity.setUsuarioModificaId(requestAso.getUsuarioRegistroId());
                usuarioPorPerfilEntity.setEsEliminado(false);
                usuarioPorPerfilEntity.setFechaCreacion(LocalDateTime.now());
                usuarioPorPerfilEntity.setFechaModificacion(LocalDateTime.now());
                usuarioPorPerfilEntity.setEpsId(requestAso.getEpsId());
                jpaPerfilPorUsuarioRepository.save(usuarioPorPerfilEntity);

                    }
                }
            }

            auditoriaService.registrarAuditoriaMaestroSeguridad(
                Constantes.MODULO_SEG_USUARIOS, 
                Constantes.ACCION_SEG_CONFIGURACION, 
                "Copia de Accesos a usuario: " + usuario.getNombreUsuario(), 
                "Se copiaron los accesos del usuario : " + usuarioCopia.getNombreUsuario() + " al usuario: " + usuario.getNombreUsuario(), 
                "", 
                ""
            );

            response.setSuccess(true);
            response.setMessage("Usuario asociado correctamente");

        } catch (Exception e) {
            response.setSuccess(false);
            response.setMessage("Error al asociar usuario: " + e.getMessage());
            log.error("Error procesando la asociación: " + e.getMessage(), e);
        }

        return response;
    }
    
    public List<UsuarioListadoDTO> obtenerUsuariosDatosBasicos(Integer epsId){
        return jpaUsuarioRepository.obtenerUsuariosDatosBasicos(epsId);
    }
}
