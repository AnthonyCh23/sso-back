package org.core.otass.infrastructure.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.EventoResponseDTO;
import org.core.otass.application.dto.ListaIconoDTO;
import org.core.otass.application.dto.MaestroEstadoResponseDTO;
import org.core.otass.application.dto.MaestroTipoResponseDTO;
import org.core.otass.application.dto.PlacaResponseDTO;
import org.core.otass.application.dto.ServicioResponseDTO;
import org.core.otass.application.dto.TipoServicioResponseDTO;
import org.core.otass.application.service.MantenedorServices;
import org.core.otass.application.util.Constantes;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mantenedor")
@Tag(name = "Mantenedor", description = "Operaciones para gestión de tablas mantenedoras")
public class MantenedorController {

    private final MantenedorServices service;
    private static final String MSG_DATOS = "datos";

    @GetMapping("/maestro-tipo")
    @Operation(summary = "Buscar datos en maestro de tipos con filtros opcionales y paginación")
    public ResponseEntity<?> buscarMaestroTiposOpcionalPaginado(
        @RequestParam(required = false) Integer epsId,
        @RequestParam(required = false) String identificador,
        @RequestParam(required = false) String codigo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<MaestroTipoResponseDTO> paginaResultados = service.buscarMaestroTiposOpcionalPaginado(epsId, identificador, codigo, page, size);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    // CREAR
    @PostMapping("/maestro-tipo")
    @Operation(summary = "Crear un nuevo MaestroTipo")
    public ResponseEntity<MaestroTipoResponseDTO> crearMaestroTipo(@RequestBody MaestroTipoResponseDTO dto) {
        MaestroTipoResponseDTO creado = service.crearMaestroTipo(dto);
        return ResponseEntity.ok(creado);
    }
    // ACTUALIZAR
    @PutMapping("/maestro-tipo/{id}")
    @Operation(summary = "Actualizar MaestroTipo por ID")
    public ResponseEntity<MaestroTipoResponseDTO> actualizarMaestroTipo(
            @PathVariable Integer id,
            @RequestBody MaestroTipoResponseDTO dto) {
        MaestroTipoResponseDTO actualizado = service.actualizarMaestroTipo(id, dto);
        return ResponseEntity.ok(actualizado);
    }
    // ELIMINAR (lógico)
    @DeleteMapping("/maestro-tipo/{id}")
    @Operation(summary = "Eliminar MaestroTipo por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarMaestroTipo(@PathVariable Integer id) {
        service.eliminarMaestroTipo(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }

    @GetMapping("/maestro-estado")
    @Operation(summary = "Buscar datos en maestro de estados con filtros opcionales y paginación")
    public ResponseEntity<?> buscarMaestroEstadosOpcionalPaginado(
        @RequestParam(required = false) Integer epsId,
        @RequestParam(required = false) String identificador,
        @RequestParam(required = false) String codigo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<MaestroEstadoResponseDTO> paginaResultados = service.buscarMaestroEstadosOpcionalPaginado(epsId, identificador, codigo, page, size);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/maestro-estado")
    @Operation(summary = "Crear un nuevo MaestroEstado")
    public ResponseEntity<MaestroEstadoResponseDTO> crearMaestroEstado(@RequestBody MaestroEstadoResponseDTO dto) {
        MaestroEstadoResponseDTO creado = service.crearMaestroEstado(dto);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/maestro-estado/{id}")
    @Operation(summary = "Actualizar MaestroEstado por ID")
    public ResponseEntity<MaestroEstadoResponseDTO> actualizarMaestroEstado(
            @PathVariable Integer id,
            @RequestBody MaestroEstadoResponseDTO dto) {
        MaestroEstadoResponseDTO actualizado = service.actualizarMaestroEstado(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/maestro-estado/{id}")
    @Operation(summary = "Eliminar MaestroEstado por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarMaestroEstado(@PathVariable Integer id) {
        service.eliminarMaestroEstado(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }
    // ICONOS
    @GetMapping("/iconos-activos")
    @Operation(summary = "Listar iconos activos filtrando por epsId")
    public ResponseEntity<List<ListaIconoDTO>> listarIconosActivos(
        @RequestParam(required = false) Integer epsId
    ) {
        return ResponseEntity.ok(service.listarIconosActivos(epsId));
    }
    @GetMapping("/icono")
    @Operation(summary = "Listar iconos con paginación y filtros opcionales")
    public ResponseEntity<?> buscarIconosOpcionalPaginado(
        @RequestParam(required = false) Integer epsId,
        @RequestParam(required = false) String codigo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<ListaIconoDTO> paginaResultados = service.buscarIconosOpcionalPaginado(epsId, codigo, page, size);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }
    @PostMapping("/icono")
    @Operation(summary = "Crear un nuevo Icono")
    public ResponseEntity<ListaIconoDTO> crearIcono(@RequestBody ListaIconoDTO dto) {
        ListaIconoDTO creado = service.crearIcono(dto);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/icono/{id}")
    @Operation(summary = "Actualizar Icono por ID")
    public ResponseEntity<ListaIconoDTO> actualizarIcono(
            @PathVariable Integer id,
            @RequestBody ListaIconoDTO dto) {
        ListaIconoDTO actualizado = service.actualizarIcono(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/icono/{id}")
    @Operation(summary = "Eliminar Icono por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarIcono(@PathVariable Integer id) {
        service.eliminarIcono(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }
    //EVENTOS
    @GetMapping("/evento")
    @Operation(summary = "Buscar eventos con filtros opcionales y paginación")
    public ResponseEntity<?> buscarEventosOpcionalPaginado(
        @RequestParam(required = false) Integer epsId,
        @RequestParam(required = false) String identificador,
        @RequestParam(required = false) String codigo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<EventoResponseDTO> paginaResultados = service.buscarEventosOpcionalPaginado(epsId, identificador, codigo, page, size);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/evento")
    @Operation(summary = "Crear un nuevo Evento")
    public ResponseEntity<EventoResponseDTO> crearEvento(@RequestBody EventoResponseDTO dto) {
        EventoResponseDTO creado = service.crearEvento(dto);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/evento/{id}")
    @Operation(summary = "Actualizar Evento por ID")
    public ResponseEntity<EventoResponseDTO> actualizarEvento(
            @PathVariable Integer id,
            @RequestBody EventoResponseDTO dto) {
        EventoResponseDTO actualizado = service.actualizarEvento(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/evento/{id}")
    @Operation(summary = "Eliminar Evento por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarEvento(@PathVariable Integer id) {
        service.eliminarEvento(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }
    //PLACAS
    @GetMapping("/placa")
    @Operation(summary = "Buscar placas con filtros opcionales y paginación")
    public ResponseEntity<?> buscarPlacasOpcionalPaginado(
        @RequestParam(required = false) Integer epsId,
        @RequestParam(required = false) String codigo,
        @RequestParam(required = false) Integer tipoVehiculoId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<PlacaResponseDTO> paginaResultados = service.buscarPlacasOpcionalPaginado(epsId, codigo, tipoVehiculoId, page, size);

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/placa")
    @Operation(summary = "Crear una nueva Placa")
    public ResponseEntity<PlacaResponseDTO> crearPlaca(@RequestBody PlacaResponseDTO dto) {
        PlacaResponseDTO creada = service.crearPlaca(dto);
        return ResponseEntity.ok(creada);
    }

    @PutMapping("/placa/{id}")
    @Operation(summary = "Actualizar Placa por ID")
    public ResponseEntity<PlacaResponseDTO> actualizarPlaca(
            @PathVariable Integer id,
            @RequestBody PlacaResponseDTO dto) {
        PlacaResponseDTO actualizada = service.actualizarPlaca(id, dto);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/placa/{id}")
    @Operation(summary = "Eliminar Placa por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarPlaca(@PathVariable Integer id) {
        service.eliminarPlaca(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }
    // SERVICIOS
    @GetMapping("/servicio")
    @Operation(summary = "Buscar servicios con filtros opcionales y paginación")
    public ResponseEntity<?> buscarServiciosOpcionalPaginado(
        @RequestParam(required = false) Integer tipoServicioId,
        @RequestParam(required = false) Integer modoServicioId,
        @RequestParam(required = false) String codigo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<ServicioResponseDTO> paginaResultados = service.buscarServiciosOpcionalPaginado(
            tipoServicioId, modoServicioId, codigo, page, size
        );

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/servicio")
    @Operation(summary = "Crear un nuevo Servicio")
    public ResponseEntity<ServicioResponseDTO> crearServicio(@RequestBody ServicioResponseDTO dto) {
        ServicioResponseDTO creado = service.crearServicio(dto);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/servicio/{id}")
    @Operation(summary = "Actualizar Servicio por ID")
    public ResponseEntity<ServicioResponseDTO> actualizarServicio(
            @PathVariable Integer id,
            @RequestBody ServicioResponseDTO dto) {
        ServicioResponseDTO actualizado = service.actualizarServicio(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/servicio/{id}")
    @Operation(summary = "Eliminar Servicio por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarServicio(@PathVariable Integer id) {
        service.eliminarServicio(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }

    //TIPO SERVICIO
    @GetMapping("/tipo-servicio")
    @Operation(summary = "Buscar tipos de servicio con filtros opcionales y paginación")
    public ResponseEntity<?> buscarTipoServiciosOpcionalPaginado(
        @RequestParam Integer epsId,
        @RequestParam(required = false) Integer tipoCuadrillaId,
        @RequestParam(required = false) Integer formulario,
        @RequestParam(required = false) String codigo,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        Page<TipoServicioResponseDTO> paginaResultados = service.buscarTipoServiciosOpcionalPaginado(
            epsId, tipoCuadrillaId, formulario, codigo, page, size
        );

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put(MSG_DATOS, paginaResultados.getContent());

        Map<String, Object> paginacion = new HashMap<>();
        paginacion.put(Constantes.PAGINA_ACTUAL, paginaResultados.getNumber() + 1);
        paginacion.put(Constantes.POR_PAGINA, paginaResultados.getSize());
        paginacion.put(Constantes.TOTAL_ITEMS, paginaResultados.getTotalElements());
        paginacion.put(Constantes.TOTAL_PAGINAS, paginaResultados.getTotalPages());
        paginacion.put(Constantes.TIENE_PAGINA_SIGUIENTE, paginaResultados.hasNext());
        paginacion.put(Constantes.TIENE_PAGINA_ANTERIOR, paginaResultados.hasPrevious());

        respuesta.put(Constantes.PAGINACION, paginacion);

        return ResponseEntity.ok(respuesta);
    }

    @PostMapping("/tipo-servicio")
    @Operation(summary = "Crear un nuevo TipoServicio")
    public ResponseEntity<TipoServicioResponseDTO> crearTipoServicio(@RequestBody TipoServicioResponseDTO dto) {
        TipoServicioResponseDTO creado = service.crearTipoServicio(dto);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/tipo-servicio/{id}")
    @Operation(summary = "Actualizar TipoServicio por ID")
    public ResponseEntity<TipoServicioResponseDTO> actualizarTipoServicio(
            @PathVariable Integer id,
            @RequestBody TipoServicioResponseDTO dto) {
        TipoServicioResponseDTO actualizado = service.actualizarTipoServicio(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/tipo-servicio/{id}")
    @Operation(summary = "Eliminar TipoServicio por ID (eliminación lógica)")
    public ResponseEntity<Map<String, String>> eliminarTipoServicio(@PathVariable Integer id) {
        service.eliminarTipoServicio(id);
        Map<String, String> respuesta = new HashMap<>();
        respuesta.put(Constantes.MENSAJE_LABEL, Constantes.ELIMINADO_CORRECTAMENTE);
        return ResponseEntity.ok(respuesta);
    }

}