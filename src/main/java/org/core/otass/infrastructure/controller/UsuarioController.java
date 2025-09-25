package org.core.otass.infrastructure.controller;

import org.core.otass.application.dto.ActualizaContraseniaRequestDTO;
import org.core.otass.application.dto.CopiarAccesosRequestDTO;
import org.core.otass.application.dto.EnviarCodigoVerificacionRequestDTO;
import org.core.otass.application.dto.EnviarReinicioContraseniaRequestDTO;
import org.core.otass.application.dto.UsuarioAccesoRequestDTO;
import org.core.otass.application.dto.UsuarioCorreoRequestDTO;
import org.core.otass.application.dto.UsuarioEditarRequestDTO;
import org.core.otass.application.dto.UsuarioEliminarRequestDTO;
import org.core.otass.application.dto.UsuarioRegistroRequestDTO;
import org.core.otass.application.dto.UsuarioRequestDTO;
import org.core.otass.application.service.UsuarioService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController
@RequestMapping("/api/usuario")
@RequiredArgsConstructor
@Tag(name = "Usuario", description = "Operaciones realizadas con el usuario")
public class UsuarioController {

    private final UsuarioService service;

    @PostMapping("/listarUsuarios")
    @Operation(summary = "Obtiene usuario activo")
    public ResponseEntity<?> listarUsuario(@Valid @RequestBody UsuarioRequestDTO request) {
        return ResponseEntity.ok(service.listarUsuario(request));
    }

    @PostMapping("/enviar-codigo")
    @Operation(summary = "enviar codigo por correo")
    public ResponseEntity<?> enviarCodigoVerificacion(@Valid @RequestBody EnviarCodigoVerificacionRequestDTO request) {
        return ResponseEntity.ok(service.enviarcodigoverificacion(request.getEmail()));
    }

    @PostMapping("/buscar-codigoVerificacion")
    @Operation(summary = "obtener codigo de verificacion")
    public ResponseEntity<?> obtenerCodigoVerificacion(@Valid @RequestBody EnviarCodigoVerificacionRequestDTO request) {
        return ResponseEntity
                .ok(service.obtenerCodigoVerificacion(request.getEmail(), request.getCodigoVerificacion()));
    }

    @PostMapping("/cambio-contrasenia")
    @Operation(summary = "cambio de contraseña")
    public ResponseEntity<?> cambiarcontrasenia(@Valid @RequestBody ActualizaContraseniaRequestDTO request) {
        return ResponseEntity.ok(service.cambiarcontrasenia(request.getEmail(), request.getCodigoVerificacion(),
                request.getContrasenia()));
    }

    @PostMapping("/validacion-usuario")
    @Operation(summary = "Valida cuantos usuarios existen iguales")
    public ResponseEntity<?> validarUsuario(@Valid @RequestBody UsuarioAccesoRequestDTO request) {
        return ResponseEntity.ok(service.validarUsuario(request));
    }

    @PostMapping("/registrar-usuario")
    @Operation(summary = "Registrar Usuario", description = "Registra usuarios.")
    public ResponseEntity<?> registrarUsuario(@RequestBody UsuarioRegistroRequestDTO request) {
        return ResponseEntity.ok(service.registrarUsuario(request));
    }

    @PostMapping("/listarUsuarios-Correo")
    @Operation(summary = "Obtiene usuarios con correos activos")
    public ResponseEntity<?> listarUsuarioCorreo(@Valid @RequestBody UsuarioCorreoRequestDTO request) {
        return ResponseEntity.ok(service.listarUsuarioCorreo(request.getEpsId(), request.getNombre()));
    }

    @PostMapping("/Enviar-Reinicio-Contrasenia")
    @Operation(summary = "enviar reinicio de contraseña")
    public ResponseEntity<?> enviarContraseniaCorreo(@Valid @RequestBody EnviarReinicioContraseniaRequestDTO request) {
        return ResponseEntity.ok(service.enviarContraseniaCorreo(request.getCodigo(), request.getCorreo(),
                request.getContrasenia(), request.getNombre()));
    }

    @PostMapping("/Editar-usuario")
    @Operation(summary = "Editar Usuario", description = "Edita usuarios")
    public ResponseEntity<?> editarUsuario(@RequestBody UsuarioEditarRequestDTO request) {
        return ResponseEntity.ok(service.editarUsuario(request));
    }

    @PostMapping("/EliminarUsuario")
    @Operation(summary = "Eliminar Usuario", description = "Eliminar usuario")
    public ResponseEntity<?> eliminarUsuario(@RequestBody UsuarioEliminarRequestDTO request) {
        return ResponseEntity.ok(service.eliminarUsuario(request));
    }

    @PostMapping("/Asociar-accesos")
    @Operation(summary = "Copiar Accesos", description = "Replica configuraciones del perfil y rol")
    public ResponseEntity<?> asociarAccesos(@RequestBody CopiarAccesosRequestDTO request) {
        return ResponseEntity.ok(service.asociarAccesos(request));
    }

    @GetMapping("/obtener-usuarios-datos-basicos")
    public ResponseEntity<?> obtenerUsuariosDatosBasicos(@RequestParam Integer epsId) {
        return ResponseEntity.ok(service.obtenerUsuariosDatosBasicos(epsId));
    }
}
