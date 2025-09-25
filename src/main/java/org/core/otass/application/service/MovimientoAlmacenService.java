package org.core.otass.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.core.otass.application.dto.EmailRequestDTO;
import org.core.otass.application.dto.materiales.MaterialMovimientoRequestDTO;
import org.core.otass.application.dto.materiales.MovimientoAlmacenRequestDTO;
import org.core.otass.application.dto.movimientos.KardexDTO;
import org.core.otass.application.dto.movimientos.KardexMovimientoDTO;
import org.core.otass.application.dto.movimientos.KardexResponseDTO;
import org.core.otass.application.dto.movimientos.MaterialMovimientoResponseDTO;
import org.core.otass.application.dto.movimientos.MaterialStockDTO;
import org.core.otass.application.dto.movimientos.MovimientoAlmacenResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.MovimientoAlmacenException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AlmacenEntity;
import org.core.otass.infrastructure.persistence.entity.CorrelativoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.core.otass.infrastructure.persistence.entity.MaterialMovimientoEntity;
import org.core.otass.infrastructure.persistence.entity.MovimientoAlmacenEntity;
import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.core.otass.infrastructure.persistence.entity.StockEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAlmacenRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCorrelativoRepositorio;
import org.core.otass.infrastructure.persistence.repository.JpaEpsRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialMovimientoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMovimientoAlmacenRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalRepository;
import org.core.otass.infrastructure.persistence.repository.JpaStockRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovimientoAlmacenService {

    private final JpaMovimientoAlmacenRepository movimientoAlmacenRepository;
    private final JpaMaterialMovimientoRepository materialMovimientoRepository;
    private final JpaEpsRepository epsRepository;
    private final JpaMaestroTipoRepository maestroTipoRepository;
    private final JpaAlmacenRepository almacenRepository;
    private final JpaMaterialRepository materialRepository;
    private final JpaStockRepository stockRepository;
    private final JpaPersonalRepository personalRepository;
    private final JpaCorrelativoRepositorio jpaCorrelativoRepositorio;
    private final LogAuditoriaAccionesService auditoriaService;
    private final EmailService emailService;
    private final JpaUsuarioRepository jpaUsuarioRepository;

    private static final String MSG_EPS_ID = " en EPS ID: ";

    @Transactional
    public MovimientoAlmacenResponseDTO registrarMovimiento(MovimientoAlmacenRequestDTO dto) {
        MovimientoAlmacenResponseDTO response = new MovimientoAlmacenResponseDTO();
        MaestroTipoEntity tipoMovimiento = maestroTipoRepository.findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(
                dto.getEpsId(), dto.getCodigoTipoMovimiento(), Constantes.IDENTIFICADOR_MAESTROTIPO_TIPO_MOVIMIENTO)
                .orElseThrow(() -> new MovimientoAlmacenException("Tipo movimiento no encontrado"));
        AlmacenEntity almacen = almacenRepository.findById(dto.getAlmacenId())
                .orElseThrow(() -> new MovimientoAlmacenException("Almacén no encontrado"));
        
        List<String> errores = validarStockMateriales(dto, almacen, tipoMovimiento);

        // Si hay errores -> devolver DTO con lista de errores
        if (!errores.isEmpty()) {
            response.setErrores(errores);
            response.setTipoMovimiento(tipoMovimiento.getCodigo());
            response.setAlmacen(almacen.getNombre());
            return response;
        }
        
        // Crear cabecera
        MovimientoAlmacenEntity movimiento = new MovimientoAlmacenEntity();
        movimiento.setEps(epsRepository.findById(dto.getEpsId())
                .orElseThrow(() -> new MovimientoAlmacenException("EPS no encontrada")));
        CorrelativoEntity correlativo = jpaCorrelativoRepositorio.findByEps_IdAndTipo_CodigoAndTipo_IdentificadorAndTipo_EsEliminadoFalse(
            dto.getEpsId(), "0003", "6")
                .orElseThrow(() -> new MovimientoAlmacenException(Constantes.CORRELATIVO_NO_ENCONTRADO));
        long numeroActual = Long.parseLong(correlativo.getNumeroCorrelativo());
        long nuevoNumero = numeroActual + 1;
        correlativo.setNumeroCorrelativo(String.format("%010d", nuevoNumero)); // mantiene 10 dígitos
        movimiento.setNumeroMovimientoAlmacen(correlativo.getNumeroCorrelativo());
        movimiento.setTipoMovimiento(tipoMovimiento);
        movimiento.setAlmacen(almacen);
        movimiento.setFecha(dto.getFecha());
        movimiento.setReferenciaId(dto.getReferenciaId());
        movimiento.setPersonaRecibeId(dto.getPersonaRecibeId());
        movimiento.setFechaCreacion(LocalDateTime.now());

        MovimientoAlmacenEntity savedMovimiento = movimientoAlmacenRepository.save(movimiento);

        List<MaterialStockDTO> materialesFueraStock = new ArrayList<>();
        // Crear detalle de materiales
        for (MaterialMovimientoRequestDTO matDto : dto.getMateriales()) {
            MaterialMovimientoEntity detalle = new MaterialMovimientoEntity();
            detalle.setMovimientoAlmacen(savedMovimiento);
            MaterialEntity material = materialRepository.findByCodigoAndEps_Id(matDto.getCodigoMaterial(), dto.getEpsId())
                    .orElseThrow(() -> new MovimientoAlmacenException("Material con código " + matDto.getCodigoMaterial() + " no encontrado"));
            detalle.setMaterial(material);
            detalle.setCodigo(matDto.getCodigoMaterial());
            detalle.setCantidadSalida(matDto.getCantidadSalida());
            detalle.setPrecioUnitario(matDto.getPrecioUnitario());
            detalle.setValor(matDto.getValor());
            detalle.setCantidadRequerida(matDto.getCantidadRequerida());
            detalle.setFechaCreacion(LocalDateTime.now());
            materialMovimientoRepository.save(detalle);
            StockEntity stock = stockRepository.findByMaterial_IdAndAlmacen_Id(material.getId(), almacen.getId()).orElseGet(() -> {
                StockEntity nuevo = new StockEntity();
                nuevo.setMaterial(material);
                nuevo.setAlmacen(almacen);
                nuevo.setCantidad(0);
                nuevo.setFechaActualizacion(LocalDateTime.now());
                return nuevo;
            });
            if (tipoMovimiento.getCodigo().equals(Constantes.CODIGO_TIPO_MOVIMIENTO_ENTRADA)) {
                stock.setCantidad(stock.getCantidad() + detalle.getCantidadSalida().intValue());
            } else if (tipoMovimiento.getCodigo().equals(Constantes.CODIGO_TIPO_MOVIMIENTO_SALIDA)) {
                stock.setCantidad(stock.getCantidad() - detalle.getCantidadSalida().intValue());
            }
            stock.setFechaActualizacion(LocalDateTime.now());
            stockRepository.save(stock);

            // Validación fuera de stock
            if (stock.getCantidad() <= material.getStockMinimo()) {
                materialesFueraStock.add(
                    new MaterialStockDTO(
                        material.getCodigo(),
                        material.getNombre(),
                        stock.getCantidad(),
                        matDto.getCantidadRequerida()
                    )
                );
            }
        }

        // Si hubo materiales sin stock, enviar correo
        if (!materialesFueraStock.isEmpty()) {
            envioCorreo(almacen, materialesFueraStock);
        }

        // Registrar auditoría de creación de almacén
        String regdOrdn = "Registro de movimiento";
        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_ALMACEN_ITINERANTE,
                Constantes.ACCION_CREACION,
                regdOrdn + " N° " + savedMovimiento.getNumeroMovimientoAlmacen(),
                regdOrdn + " N° " + savedMovimiento.getNumeroMovimientoAlmacen(),
                "",
                "");

        return toResponseDTO(savedMovimiento);
    }

    public List<String> validarStockMateriales(MovimientoAlmacenRequestDTO dto, AlmacenEntity almacen, MaestroTipoEntity tipoMovimiento) {
        List<String> errores = new ArrayList<>();

        for (MaterialMovimientoRequestDTO matDto : dto.getMateriales()) {
            MaterialEntity material = materialRepository.findByCodigoAndEps_Id(matDto.getCodigoMaterial(), dto.getEpsId())
                    .orElseThrow(() -> new MovimientoAlmacenException("Material con código " + matDto.getCodigoMaterial() + " no encontrado"));

            StockEntity stock = stockRepository.findByMaterial_IdAndAlmacen_Id(material.getId(), almacen.getId())
                    .orElseGet(() -> {
                        StockEntity nuevo = new StockEntity();
                        nuevo.setMaterial(material);
                        nuevo.setAlmacen(almacen);
                        nuevo.setCantidad(0);
                        return nuevo;
                    });

            if (tipoMovimiento.getCodigo().equals(Constantes.CODIGO_TIPO_MOVIMIENTO_SALIDA)) {
                int disponible = stock.getCantidad();
                int solicitado = matDto.getCantidadSalida().intValue();

                if (solicitado > disponible) {
                    errores.add("Material " + material.getCodigo()
                            + " - Stock disponible: " + disponible
                            + ", solicitado: " + solicitado);
                }
            }
        }
        return errores;
    }

    public void envioCorreo(AlmacenEntity almacen, List<MaterialStockDTO> materialesFueraStock) {
        EmailRequestDTO emailRequest = new EmailRequestDTO();
        emailRequest.setEpsId(almacen.getEps().getId());

        MaestroTipoEntity tipoMensaje = maestroTipoRepository
            .findByEpsIdAndCodigoAndIdentificadorAndEsEliminadoFalse(
                almacen.getEps().getId(),
                Constantes.CODIGO_TIPO_MENSAJE_EMAIL,
                Constantes.IDENTIFICADOR_TIPO_MENSAJE)
            .orElseThrow(() -> new MovimientoAlmacenException("Tipo de mensaje no encontrado"));

        emailRequest.setTipoMensajeId(tipoMensaje.getId());

        if (almacen.getEncargado() != null && almacen.getEncargado().getCorreoNotificacion() != null && 
                !almacen.getEncargado().getCorreoNotificacion().isBlank()) {
            emailRequest.setTo(List.of(almacen.getEncargado().getCorreoNotificacion()));
        } else {
            // No hay destinatario, no se envía correo
            log.warn("No se enviará correo: Almacén {} no tiene encargado con correo configurado.", almacen.getId());
            return;
        }

        Map<String, Object> variables = new HashMap<>();
        variables.put("nombre", 
            almacen.getEncargado() != null 
                ? almacen.getEncargado().getNombreCompleto() 
                : "Encargado de almacén");

        if (materialesFueraStock.size() == 1) {
            variables.put("codigoMaterial", materialesFueraStock.get(0).getCodigo());
            variables.put("nombreMaterial", materialesFueraStock.get(0).getNombre());
            variables.put("stockActual", materialesFueraStock.get(0).getStockActual());
            variables.put("cantidadRequerida", materialesFueraStock.get(0).getCantidadRequerida());
            emailRequest.setAsuntoPersonalizado("Material fuera de stock: " + materialesFueraStock.get(0).getNombre());
        } else {
            variables.put("materialesFueraStock", materialesFueraStock);
            emailRequest.setAsuntoPersonalizado("Materiales fuera de stock");
        }

        emailRequest.setCodigoPlantilla(Constantes.CODIGO_PLANTILLA_CORREO_STOCK_MATERIAL);

        emailRequest.setVariablesPlantilla(variables);

        emailService.enviarCorreo(emailRequest);
    }

    public Integer obtenerStockActual(Integer epsId, String codigoMaterial, Integer almacenId) {
        AlmacenEntity almacen = almacenRepository.findById(almacenId)
                .orElseThrow(() -> new MovimientoAlmacenException("Almacén no encontrado"));

        return materialRepository.findByCodigoAndEps_Id(codigoMaterial, epsId)
                .flatMap(material -> stockRepository.findByMaterial_IdAndAlmacen_Id(material.getId(), almacen.getId()))
                .map(StockEntity::getCantidad)
                .orElse(0);
    }

    @Transactional(readOnly = true)
    public Page<MovimientoAlmacenResponseDTO> listarPorEps(Integer epsId, String numeroMovAlm, String codigoTipoMovimiento, Integer almacenId, Integer pagina, Integer tamanioPagina) {
        Pageable pageable = PageRequest.of(
            pagina != null ? pagina - 1 : 0,
            tamanioPagina != null ? tamanioPagina : 10
        );
        Page<MovimientoAlmacenEntity> movimientos = movimientoAlmacenRepository.listarPorEps(epsId, numeroMovAlm, codigoTipoMovimiento, almacenId, pageable);

        return movimientos.map(this::toResponseDTO);
    }

    private MovimientoAlmacenResponseDTO toResponseDTO(MovimientoAlmacenEntity entity) {
        MovimientoAlmacenResponseDTO dto = new MovimientoAlmacenResponseDTO();
        dto.setId(entity.getId());
        dto.setTipoMovimiento(entity.getTipoMovimiento() != null ? entity.getTipoMovimiento().getNombre() : null);
        dto.setAlmacen(entity.getAlmacen() != null ? entity.getAlmacen().getNombre() : null);
        dto.setNumeroMovimientoAlmacen(entity.getNumeroMovimientoAlmacen());
        dto.setFecha(entity.getFecha());
        dto.setReferenciaId(entity.getReferenciaId());
        dto.setPersonaRecibeId(entity.getPersonaRecibeId());
        PersonalEntity personal = personalRepository.findByIdAndEsEliminadoFalseAndEps_Id(entity.getPersonaRecibeId(), entity.getEps().getId())
                .orElse(null);
        dto.setNombrePersonaRecibe(personal != null ? personal.getNombreCompleto() : null);

        if (entity.getMateriales() != null) {
            dto.setMateriales(entity.getMateriales().stream().map(mat -> {
                MaterialMovimientoResponseDTO mDto = new MaterialMovimientoResponseDTO();
                mDto.setCodigo(mat.getCodigo());
                mDto.setNombreMaterial(mat.getMaterial() != null ? mat.getMaterial().getNombre() : null);
                mDto.setCantidad(mat.getCantidadSalida() != null ? mat.getCantidadSalida() : mat.getCantidadRequerida());
                mDto.setPrecioUnitario(mat.getPrecioUnitario());
                mDto.setValor(mat.getValor());
                return mDto;
            }).toList());
        }

        return dto;
    }

    public KardexResponseDTO obtenerKardex(Integer almacenId, String codigoMaterial, LocalDate fechaInicio, LocalDate fechaFin) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        Integer epsId = jpaUsuarioRepository.obtenerEpsIdPorUsuarioId(usuarioId)
            .orElseThrow(() -> new MovimientoAlmacenException("Eps no encontrada"));

        if (!almacenRepository.existsByIdAndEps_IdAndEsEliminadoFalse(almacenId, epsId)) {
            throw new MovimientoAlmacenException("No se encontró almacén con ID: " + almacenId + MSG_EPS_ID + epsId);
        }

        MaterialEntity entity = materialRepository.findByCodigoAndEps_Id(codigoMaterial, epsId)
            .orElseThrow(() -> new MovimientoAlmacenException(
                "No se encontró material con código: " + codigoMaterial + MSG_EPS_ID + epsId));

        List<KardexMovimientoDTO> filas;

        if (fechaInicio != null && fechaFin != null) {

            filas = materialMovimientoRepository.listarMovimientosKardexPorMes(
                epsId,
                almacenId,
                entity.getId(),
                fechaInicio.atStartOfDay(),
                fechaFin.plusDays(1).atStartOfDay()
            );
        } else {
            filas = materialMovimientoRepository.listarMovimientosKardex(
                epsId,
                almacenId,
                entity.getId()
            );
        }

        filas.sort(Comparator
            .comparing(KardexMovimientoDTO::materialId)
            .thenComparing(KardexMovimientoDTO::almacenId)
            .thenComparing(KardexMovimientoDTO::fechaMovimiento)
            .thenComparing(KardexMovimientoDTO::numeroMovimiento));

        // Saldo acumulado
        Map<String, BigDecimal> saldoPorClave = new HashMap<>();
        List<KardexDTO> resultado = new ArrayList<>(filas.size());

        BigDecimal totalDisponible;
        BigDecimal totalEntrada = BigDecimal.ZERO;
        BigDecimal totalSalida = BigDecimal.ZERO;
        BigDecimal saldoFinal = BigDecimal.ZERO;

        for (KardexMovimientoDTO f : filas) {
            String clave = f.materialId() + "#" + f.almacenId();
            BigDecimal saldoPrevio = saldoPorClave.getOrDefault(clave, BigDecimal.ZERO);

            // Mostrar el saldo previo como "cantidadDisponible"
            KardexDTO dto = new KardexDTO(
                f.codigoMaterial(),
                f.nombreMaterial(),
                f.unidadMedida(),
                f.fechaMovimiento(),
                f.numeroMovimiento(),
                f.detalleMovimiento(),
                saldoPrevio, // antes de aplicar el movimiento
                f.cantidadEntrada(),
                f.cantidadSalida()
            );

            resultado.add(dto);

            // luego actualizar el saldo
            BigDecimal saldoNuevo = saldoPrevio
                .add(f.cantidadEntrada())
                .subtract(f.cantidadSalida());

            saldoPorClave.put(clave, saldoNuevo);

            // acumular totales
            totalEntrada = totalEntrada.add(dto.cantidadEntrada());
            totalSalida = totalSalida.add(dto.cantidadSalida());
            saldoFinal = saldoNuevo;
        }

        totalDisponible = saldoFinal;

        return new KardexResponseDTO(resultado, totalDisponible, totalEntrada, totalSalida);

    }

}
