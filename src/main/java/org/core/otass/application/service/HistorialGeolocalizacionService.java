package org.core.otass.application.service;

import org.core.otass.application.dto.GeoreferenciacionListadoDTO;
import org.core.otass.application.dto.HistorialGeolocalizacionDetalleDTO;
import org.core.otass.application.dto.RegistrarGeolocalizacionDTO;
import org.core.otass.domain.model.HistorialGeolocalizacionOrden;
import org.core.otass.application.dto.UTMDatosDTO;
import org.core.otass.infrastructure.persistence.repository.JpaHistorialGeolocalizacionOrdenRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class HistorialGeolocalizacionService {

    private final JpaHistorialGeolocalizacionOrdenRepository repository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;

    public List<GeoreferenciacionListadoDTO> filtrarGeolocalizaciones(String nroOrden, Integer tipoOrden, Integer estado, Integer nEpsId) {
        List<Object[]> resultados = repository.filtrarGeolocalizaciones(nroOrden, tipoOrden, estado, nEpsId);

        return resultados.stream()
                .map(obj -> new GeoreferenciacionListadoDTO(
                    (Integer) obj[0], // ID del historial
                    (String) obj[1], // nroOrden
                    (Integer) obj[2], // tipoOrden
                    (String) obj[3], // ubicacionCapturada
                    ((Timestamp) obj[4]).toLocalDateTime(), // fechaCaptura
                    (Integer) obj[5], // estado
                    (String) obj[6], // estadoDescripcion
                    (String) obj[7], // tipoOrdenDescripcion
                    (String) obj[8] // colorEstado
                ))
                .collect(Collectors.toList());
    }

    public Page<GeoreferenciacionListadoDTO> filtrarGeolocalizacionesPaginado(
        String nroOrden, Integer tipoOrden, Integer estado, Integer nEpsId,
        int pagina, int tamanioPagina) {

        Pageable pageable = PageRequest.of(pagina - 1, tamanioPagina);
        Page<Object[]> resultados = repository.filtrarGeolocalizacionesPaginado(nroOrden, tipoOrden, estado, nEpsId, pageable);

        return resultados.map(obj -> new GeoreferenciacionListadoDTO(
                (Integer) obj[0], // ID del historial
                (String) obj[1], // nroOrden
                (Integer) obj[2], // tipoOrden
                (String) obj[3], // ubicacionCapturada
                ((Timestamp) obj[4]).toLocalDateTime(), // fechaCaptura
                (Integer) obj[5], // estado
                (String) obj[6], // estadoDescripcion
                (String) obj[7], // tipoOrdenDescripcion
                (String) obj[8]  // colorEstado
        ));
    }

    public HistorialGeolocalizacionDetalleDTO registrarGeolocalizacion(RegistrarGeolocalizacionDTO dto) {
        // Determinar los estados según EPS
        Integer estadoRegistrado;
        Integer estadoAtendido;
        Integer estadoDesestimado;
        if (dto.getnEpsId() != null && dto.getnEpsId().equals(3)) {
            estadoRegistrado = 23;
            estadoAtendido = 24;
            estadoDesestimado = 25;
        } else {
            estadoRegistrado = 11;
            estadoAtendido = 12;
            estadoDesestimado = 13;
        }

        // Buscar si ya existe un registro con el mismo nOrdenTrabajoId y estado correspondiente
        List<HistorialGeolocalizacionOrden> existentes = repository.findByOrdenTrabajoIdAndEsEliminadoFalse(dto.getnOrdenTrabajoId());
        for (HistorialGeolocalizacionOrden existente : existentes) {
            if (existente.getEstadoId().equals(estadoAtendido)) {
                throw new IllegalStateException("No se puede registrar geolocalización porque la orden ya está Atendida.");
            }
            if (existente.getEstadoId().equals(estadoRegistrado) || existente.getEstadoId().equals(estadoDesestimado)) {
                existente.setEsEliminado(true);
                repository.save(existente);
            }
        }
        
        // Crear la nueva entidad
        HistorialGeolocalizacionOrden entidad = new HistorialGeolocalizacionOrden();
        entidad.setOrdenTrabajoId(dto.getnOrdenTrabajoId());
        entidad.setUsuarioRegistraId(dto.getnUsuarioRegistraId());
        entidad.setLatitud(dto.getnLatitud());
        entidad.setLongitud(dto.getnLongitud());
        entidad.setComentarioCaptura(dto.getcComentarioCaptura());
        entidad.setEstadoId(estadoRegistrado);
        entidad.setEsEliminado(false);
        entidad.setFechaCreacion(LocalDateTime.now());
        entidad.setEpsId(dto.getnEpsId());

        // Guardar en la base de datos
        HistorialGeolocalizacionOrden guardado = repository.save(entidad);

        // Consultar datos combinados
        List<Object[]> datosCombinados = repository.obtenerDatosCombinados(guardado.getId());
        if (datosCombinados == null || datosCombinados.isEmpty()) {
            throw new IllegalArgumentException("No se encontraron datos combinados para el ID de historial: " + guardado.getId());
        }

        // Extraer los datos del primer resultado
        Object[] datos = datosCombinados.get(0);
        String nroOrden = (String) datos[0]; // Número de orden
        Integer usuarioRegistraId = (Integer) datos[1]; // ID del usuario que registra
        String georeferenciaOriginal = (String) datos[2]; // Ubicación capturada
        String georeferenciaCorregida = (String) datos[3]; // Georeferencia corregida
        LocalDateTime fechaRegistro = ((Timestamp) datos[4]).toLocalDateTime(); // Fecha de captura
        String comentario = (String) datos[5]; // Comentario de actualización

        // Construir y devolver el DTO genérico
        return new HistorialGeolocalizacionDetalleDTO(
                nroOrden,
                georeferenciaOriginal,
                georeferenciaCorregida, 
                fechaRegistro,
                comentario,
                null,
                null,
                null,
                null, // Usuario modificación no aplica aquí
                null, // Fecha modificación no aplica aquí
                1, // Estado inicial
                usuarioRegistraId
        );
    }

    public HistorialGeolocalizacionDetalleDTO visualizarDetalle(Integer historialId) {
        double latitud = 0;
        double longitud = 0;
        List<Object[]> datosCombinados = repository.obtenerDatosCombinados(historialId);
        if (datosCombinados == null || datosCombinados.isEmpty()) {
            throw new IllegalArgumentException("No se encontraron datos para el ID de historial: " + historialId);
        }
    
        Object[] datos = datosCombinados.get(0);
        String nroOrden = (String) datos[0];
        String georeferenciaOriginal = (String) datos[2];
        String georeferenciaCorregida = (String) datos[3]; // No aplica aquí
        LocalDateTime fechaRegistro = ((Timestamp) datos[4]).toLocalDateTime();
        String comentario = (String) datos[5];
        String direccion = (String) datos[6]; // Direccion
        String referencia = (String) datos[7]; // Referencia

        String[] latxlong = georeferenciaCorregida.split("/");
        latitud = Double.parseDouble(latxlong[0].trim());
        longitud = Double.parseDouble(latxlong[1].trim());

        UTMDatosDTO resultado = convertidorUTM(latitud, longitud);

        return new HistorialGeolocalizacionDetalleDTO(
                nroOrden,
                georeferenciaOriginal,
                georeferenciaCorregida, // Georeferencia corregida no aplica aquí
                fechaRegistro,
                comentario,
                direccion,
                referencia,
                resultado,
                null, // Usuario modificación no aplica aquí
                null, // Fecha modificación no aplica aquí
                null, // Estado no aplica aquí
                null
        );
    }

    public HistorialGeolocalizacionDetalleDTO cambioDeEstado(Integer historialId, Integer nuevoEstado, String comentario, Integer usuarioModificacion) {
        // Obtener la entidad desde la base de datos
        HistorialGeolocalizacionOrden entidad = repository.findById(historialId)
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el historial con ID: " + historialId));
        String nombreEstadoActual = jpaMaestroEstadoRepository.obtenerNombreEstadoPorId(entidad.getEstadoId());
        // Validar que el estado actual sea "Registrado")
        if (!"Registrado".equalsIgnoreCase(nombreEstadoActual)) {
        throw new IllegalStateException("No se puede cambiar el estado porque el historial no está en estado 'Registrado'.");
        }

        // Actualizar el estado en la base de datos
        entidad.setEstadoId(nuevoEstado); // 12 = Atendido, 13 = Desestimado
        entidad.setComentarioActualizacion(comentario);
        entidad.setFechaModificacion(LocalDateTime.now());
        entidad.setUsuarioModificacion(usuarioModificacion);
        repository.save(entidad);

        // Construir y devolver el DTO genérico
        return new HistorialGeolocalizacionDetalleDTO(
                null, // Número de orden no aplica aquí
                null, // Georeferencia original no aplica aquí
                null, // Georeferencia corregida no aplica aquí
                null, // Fecha registro no aplica aquí
                comentario,
                null,
                null,
                null,
                usuarioModificacion,
                entidad.getFechaModificacion(),
                nuevoEstado,
                null // ID del usuario que registra no aplica aquí
        );
    }

    public UTMDatosDTO convertidorUTM(double lat, double lon) {
        int decimalPlaces = 9; // Número de decimales deseado

        // Calcular la zona UTM
        int zona = (int)Math.floor((lon + 180) / 6) + 1;

        // Determinar hemisferio
        boolean isNorthernHemisphere = lat >= 0;
        String hemisferio = isNorthernHemisphere ? "N" : "S";
            
        // Crear CRS y transformación
        CRSFactory crsFactory = new CRSFactory();
        CoordinateTransformFactory ctFactory = new CoordinateTransformFactory();

        String epsgCode = "EPSG:" + (hemisferio.equals("N") ? "326" : "327") + String.format("%02d", zona);
        CoordinateReferenceSystem wgs84 = crsFactory.createFromName("EPSG:4326");
        CoordinateReferenceSystem utm = crsFactory.createFromName(epsgCode);
        
        CoordinateTransform transform = ctFactory.createTransform(wgs84, utm);

        // Realizar la transformación
        ProjCoordinate coordIn = new ProjCoordinate(lon, lat);
        ProjCoordinate coordOut = new ProjCoordinate();
        transform.transform(coordIn, coordOut);
       
        // 5. Formatear con precisión aumentada
        BigDecimal posicionX = BigDecimal.valueOf(coordOut.x)
                .setScale(decimalPlaces, RoundingMode.HALF_UP);
        BigDecimal posicionY = BigDecimal.valueOf(coordOut.y)
                .setScale(decimalPlaces, RoundingMode.HALF_UP);

        // Mostrar resultados
        return new UTMDatosDTO(posicionX.doubleValue(), posicionY.doubleValue(), zona, hemisferio);
    }    
}
