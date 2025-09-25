package org.core.otass.application.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.core.otass.application.dto.ArchivoAdjuntoResponseDTO;
import org.core.otass.application.dto.MessageDTO;
import org.core.otass.application.dto.UTMDatosDTO;
import org.core.otass.application.dto.catastro.ActivoInfraestructuraDTO;
import org.core.otass.application.dto.catastro.AdjuntoCatastroActivoResponseDTO;
import org.core.otass.application.dto.catastro.CampoConfiguracionDTO;
import org.core.otass.application.dto.catastro.CatalogoValoresDTO;
import org.core.otass.application.dto.catastro.CatastroActivoRequestDTO;
import org.core.otass.application.dto.catastro.CatastroEstadoRequestDTO;
import org.core.otass.application.dto.catastro.ListaCatastroRequestDTO;
import org.core.otass.application.dto.catastro.TipoActivoDTO;
import org.core.otass.application.dto.catastro.ValorMaterialDTO;
import org.core.otass.application.dto.catastro.ClaseCatalogoDTO;
import org.core.otass.application.dto.catastro.MaterialCatalogoDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.domain.exception.CuadrillaException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.entity.AdjuntoCatastroActivosOrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.CamposPorTipoActivoEntity;
import org.core.otass.infrastructure.persistence.entity.CatastroActivoEntity;
import org.core.otass.infrastructure.persistence.entity.CorrelativoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoActivoEntity;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaAdjuntoCatastroActivosOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCamposPorTipoActivoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCatastroActivoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaCorrelativoRepositorio;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoActivoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.locationtech.proj4j.CRSFactory;
import org.locationtech.proj4j.CoordinateReferenceSystem;
import org.locationtech.proj4j.CoordinateTransform;
import org.locationtech.proj4j.CoordinateTransformFactory;
import org.locationtech.proj4j.ProjCoordinate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.transaction.annotation.Transactional;

import org.core.otass.application.dto.catastro.CatastroListadoDTO;
import org.core.otass.application.dto.catastro.DatosActivosCatastroDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivoService {

    @Value("${ftp.catastros.path}")
    private String ftpPathEvidencias;

    private final JpaMaestroTipoActivoRepository maestroTipoActivoRepository;
    private final JpaCamposPorTipoActivoRepository camposPorTipoActivoRepository;
    private final JpaCatastroActivoRepository catastroActivoRepository;
    private final JpaOrdenTrabajoRepository ordenTrabajoRepository;
    private final JpaAdjuntoCatastroActivosOrdenTrabajoRepository adjuntoCatastroActivosOrdenTrabajoRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaUsuarioRepository usuarioRepository;
    private final JpaCorrelativoRepositorio jpaCorrelativoRepositorio;
    private final LogAuditoriaAccionesService auditoriaService;
    private final FtpService ftpService;

    public List<ActivoInfraestructuraDTO> obtenerActivosPorEpsId(Integer epsId, Integer tipoActivoId) {
        List<MaestroTipoActivoEntity> activos = maestroTipoActivoRepository.findActivosPrincipalesByEpsId(epsId,
                tipoActivoId);
        

        List<ActivoInfraestructuraDTO> response = new ArrayList<>();

        for (MaestroTipoActivoEntity activo : activos) {
            ActivoInfraestructuraDTO dto = new ActivoInfraestructuraDTO();
            dto.setId(activo.getId());
            dto.setNombre(activo.getNombre());
            dto.setCodigo(activo.getCodigo());
            dto.setDescripcion(activo.getDescripcion());

            // Tipos
            List<MaestroTipoActivoEntity> tipos = maestroTipoActivoRepository.findTiposByActivoId(activo.getId(),"3");
            List<TipoActivoDTO> tipoDTOs = new ArrayList<>();
            for (MaestroTipoActivoEntity tipo : tipos) {
                TipoActivoDTO tipoDTO = new TipoActivoDTO();
                tipoDTO.setId(tipo.getId());
                tipoDTO.setNombre(tipo.getNombre());
                tipoDTO.setCodigo(tipo.getCodigo());
                tipoDTO.setDescripcion(tipo.getDescripcion());
                tipoDTOs.add(tipoDTO);
            }
            dto.setTipos(tipoDTOs);

            //Materiales
            List<MaestroTipoActivoEntity> materiales = maestroTipoActivoRepository.findTiposByActivoId(activo.getId(),"6");
            List<MaterialCatalogoDTO> materialDTOs = new ArrayList<>();
            for (MaestroTipoActivoEntity material : materiales) {
                MaterialCatalogoDTO materialDTO = new MaterialCatalogoDTO();
                materialDTO.setId(material.getId());
                materialDTO.setNombre(material.getNombre());
                materialDTO.setCodigo(material.getCodigo());
                materialDTO.setDescripcion(material.getDescripcion());

                // Nivel 2: Obtener hijos del subtipo (identificador = '5')
                List<MaestroTipoActivoEntity> subClase = maestroTipoActivoRepository
                        .findTiposByActivoId(material.getId(),"5");

                 if (subClase != null && !subClase.isEmpty()) {
                    List<ClaseCatalogoDTO> hijosDTO = new ArrayList<>();
                    for (MaestroTipoActivoEntity hijo : subClase) {
                        ClaseCatalogoDTO hijoDTO = new ClaseCatalogoDTO();
                        hijoDTO.setId(hijo.getId());
                        hijoDTO.setNombre(hijo.getNombre());
                        hijoDTO.setCodigo(hijo.getCodigo());
                        hijoDTO.setDescripcion(hijo.getDescripcion());
                        hijosDTO.add(hijoDTO);
                    }
                    materialDTO.setClases(hijosDTO); // Campo clases
                 }

                materialDTOs.add(materialDTO);
            }
            dto.setMaterial(materialDTOs);

            // Configuración de campos
            List<CamposPorTipoActivoEntity> camposConfig = camposPorTipoActivoRepository
                    .findCamposAplicablesByTipoActivo(activo.getId());
            List<CampoConfiguracionDTO> campoDTOs = new ArrayList<>();
            for (CamposPorTipoActivoEntity campo : camposConfig) {
                CampoConfiguracionDTO campoDTO = new CampoConfiguracionDTO();
                campoDTO.setIdCampo(campo.getCampoCatastro().getId());
                campoDTO.setNombreCampo(campo.getCampoCatastro().getNombre());
                campoDTO.setCodigoCampo(campo.getCodigo());
                campoDTO.setAplica(campo.getAplica());
                campoDTO.setObligatorio(campo.getEsObligatorio());
                campoDTO.setRangoValor(campo.getCampoCatastro().getRangoValor());
                campoDTO.setCodigoMaestro(campo.getCampoCatastro().getCodigo());
                campoDTOs.add(campoDTO);
            }
            dto.setConfiguracion(campoDTOs);

            response.add(dto);
        }

        return response;
    }

    public List<CatalogoValoresDTO> obtenerCatalogosTecnicosPorEpsId(Integer epsId) {
        List<MaestroTipoActivoEntity> catalogos = maestroTipoActivoRepository.findCatalogosTecnicosByEpsId(epsId);

        List<CatalogoValoresDTO> response = new ArrayList<>();

        for (MaestroTipoActivoEntity catalogo : catalogos) {
            // Nivel 1: Obtener subtipos (identificador = '4')
            List<MaestroTipoActivoEntity> subtipos = maestroTipoActivoRepository
                    .findTiposByActivoId(catalogo.getId(),"4");

            if (subtipos == null || subtipos.isEmpty())
                continue;

            CatalogoValoresDTO dto = new CatalogoValoresDTO();
            dto.setId(catalogo.getId());
            dto.setNombre(catalogo.getNombre());
            dto.setCodigo(catalogo.getCodigo());
            dto.setDescripcion(catalogo.getDescripcion());

            List<ValorMaterialDTO> nivel1List = new ArrayList<>();

            for (MaestroTipoActivoEntity subtipo : subtipos) {
                ValorMaterialDTO v1 = new ValorMaterialDTO();
                v1.setId(subtipo.getId());
                v1.setNombre(subtipo.getNombre());
                v1.setCodigo(subtipo.getCodigo());
                v1.setDescripcion(subtipo.getDescripcion());

                // Nivel 2: Obtener hijos del subtipo (identificador = '5')
                List<MaestroTipoActivoEntity> hijos = maestroTipoActivoRepository
                        .findTiposByActivoId(subtipo.getId(),"5");

                if (hijos != null && !hijos.isEmpty()) {
                    List<ValorMaterialDTO> hijosDTO = new ArrayList<>();
                    for (MaestroTipoActivoEntity hijo : hijos) {
                        ValorMaterialDTO hijoDTO = new ValorMaterialDTO();
                        hijoDTO.setId(hijo.getId());
                        hijoDTO.setNombre(hijo.getNombre());
                        hijoDTO.setCodigo(hijo.getCodigo());
                        hijoDTO.setDescripcion(hijo.getDescripcion());
                        hijosDTO.add(hijoDTO);
                    }
                    v1.setValores(hijosDTO); // Campo anidado
                }

                nivel1List.add(v1);
            }

            dto.setValoresMaterial(nivel1List);
            response.add(dto);
        }

        return response;
    }

    @Transactional(rollbackFor = Exception.class)
    public CatastroActivoEntity registrarCatastroActivo(CatastroActivoRequestDTO dto) {
        CatastroActivoEntity entity = new CatastroActivoEntity();

        CorrelativoEntity correlativo = jpaCorrelativoRepositorio
                .findByEps_IdAndTipo_CodigoAndTipo_IdentificadorAndTipo_EsEliminadoFalse(
                        dto.getEpsId(), "0002", "6")
                .orElseThrow(() -> new EntityNotFoundException(Constantes.CORRELATIVO_NO_ENCONTRADO));
        long numeroActual = Long.parseLong(correlativo.getNumeroCorrelativo());
        long nuevoNumero = numeroActual + 1;
        correlativo.setNumeroCorrelativo(String.format("%012d", nuevoNumero)); // mantiene 12 dígitos

        entity.setCodigo(dto.getCodigo());
        entity.setTipoActivo(new MaestroTipoActivoEntity(dto.getTipoActivoId()));
        entity.setDescripcion(dto.getDescripcion());
        entity.setLatitud(dto.getLatitud());
        entity.setLongitud(dto.getLongitud());
        entity.setDireccion(dto.getDireccion());
        entity.setReferencia(dto.getReferencia());
        entity.setSectorOperacional(dto.getSectorOperacional());
        entity.setActivoOrigen(dto.getActivoOrigen());
        entity.setFechaIntervencion(dto.getFechaIntervencion());
        entity.setCodigoCatastro(dto.getCodigoCatastro());
        entity.setDiametro1(dto.getDiametro1());
        entity.setDiametro2(dto.getDiametro2());
        entity.setProfundidad(dto.getProfundidad());

        if (dto.getMaterialId() != null)
            entity.setMaterial(new MaestroTipoActivoEntity(dto.getMaterialId()));

        entity.setClase(dto.getClase());
        if (dto.getEstadoId() != null)
            entity.setEstado(new MaestroTipoActivoEntity(dto.getEstadoId()));
        entity.setNEmboquillados(dto.getNEmboquillados());
        entity.setVueltasTotales(dto.getVueltasTotales());
        entity.setVueltasAbierta(dto.getVueltasAbierta());
        if (dto.getEmplazamientoId() != null)
            entity.setEmplazamiento(new MaestroTipoActivoEntity(dto.getEmplazamientoId()));
        if (dto.getOperatividadId() != null)
            entity.setOperatividad(new MaestroTipoActivoEntity(dto.getOperatividadId()));
        entity.setPresionUp(dto.getPresionUp());
        entity.setPresionDown(dto.getPresionDown());
        entity.setEsEliminado(false);
        if (dto.getOrdenTrabajoId() != null) {
            OrdenTrabajoEntity ordenTrabajo = ordenTrabajoRepository.findById(dto.getOrdenTrabajoId())
                    .orElseThrow(() -> new IllegalArgumentException("Orden de trabajo no encontrada"));
            entity.setOrdenTrabajo(ordenTrabajo);
        }
        MaestroEstadoEntity estadoOrden = jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(
                        "0001", "O006", dto.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException("Estado de orden no encontrado"));
        entity.setMaestroEstado(estadoOrden);
        entity.setNroCatastro(correlativo.getNumeroCorrelativo());
        if (dto.getUnidadMedidaDiametro1() != null)
            entity.setUnidadMedidaDiametro1(new MaestroTipoActivoEntity(dto.getUnidadMedidaDiametro1()));
        if (dto.getUnidadMedidaDiametro2() != null)
            entity.setUnidadMedidaDiametro2(new MaestroTipoActivoEntity(dto.getUnidadMedidaDiametro2()));
        if (dto.getDiametroId1() != null)
            entity.setDiametroId1(new MaestroTipoActivoEntity(dto.getDiametroId1()));
        if (dto.getDiametroId2() != null)
            entity.setDiametroId2(new MaestroTipoActivoEntity(dto.getDiametroId2()));
        if (dto.getClaseId() != null)
            entity.setClaseId(new MaestroTipoActivoEntity(dto.getClaseId()));

        if (dto.getTipoCatastroId() != null)
            entity.setTipoCatastroId(new MaestroTipoActivoEntity(dto.getTipoCatastroId()));
        
        if (dto.getPavimentoId() != null)
            entity.setPavimentoId(new MaestroTipoActivoEntity(dto.getPavimentoId()));

        Integer idUsuario = JwtAuthenticatedUser.getIdUsuario();
        UsuarioEntity usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new EntityNotFoundException(Constantes.USUARIO_NO_ENCONTRADO));
        entity.setUsuarioRegistra(usuario);
        entity.setLongitudActivo(dto.getLongitudActivo());

        CatastroActivoEntity guardado = catastroActivoRepository.save(entity);

        auditoriaService.registrarAuditoriaConTipoMaestro(
            Constantes.MODULO_CATASTROTECNICO,
            Constantes.ACCION_CREACION,
            "Registro catastro técnivo Nro: " + entity.getNroCatastro(),
            "",
            "",
            ""
        );

        return guardado;        

    }

    public void guardarAdjuntos(List<MultipartFile> archivos,
            CatastroActivoEntity catastroActivo, Integer epsId) {

        for (MultipartFile archivo : archivos) {
            try {
                String originalFilename = archivo.getOriginalFilename();
                String extension = Objects.requireNonNull(originalFilename)
                        .substring(originalFilename.lastIndexOf('.') + 1);

                OrdenTrabajoEntity orden = ordenTrabajoRepository
                        .findByIdAndEps_IdAndEsEliminadoFalse(catastroActivo.getOrdenTrabajo().getId(), epsId);

                String nombreSinExtension = originalFilename.substring(0, originalFilename.lastIndexOf('.'));
                String nombreFinal = String.format("%s_%d%s.%s", nombreSinExtension, epsId, orden.getNumeroOrden(),
                        extension);

                if (archivo.isEmpty()) {
                    throw new CuadrillaException("Archivo vacío o nulo: " + archivo.getOriginalFilename());
                }

                ftpService.uploadFile(ftpPathEvidencias, nombreFinal, archivo.getInputStream());

                AdjuntoCatastroActivosOrdenTrabajoEntity adjunto = new AdjuntoCatastroActivosOrdenTrabajoEntity();
                adjunto.setCatastroActivo(catastroActivo);
                adjunto.setFormato(extension);
                adjunto.setNombreOriginalArchivo(originalFilename);
                adjunto.setArchivo(nombreFinal);
                adjunto.setFechaCreacion(LocalDateTime.now());
                adjunto.setEsEliminado(false);
                adjuntoCatastroActivosOrdenTrabajoRepository.save(adjunto);

            } catch (IOException e) {
                throw new CuadrillaException("Error al subir imagen: " + archivo.getOriginalFilename(), e);
            }
        }
    }

    public void guardarEvidenciasSiExisten(List<MultipartFile> evidencias,
            CatastroActivoEntity registro,
            Integer epsId) {
        if (evidencias == null || evidencias.isEmpty()) {
            return;
        }
        guardarAdjuntos(evidencias, registro, epsId);
    }

    public Page<CatastroListadoDTO> listarCatastrosActivos(ListaCatastroRequestDTO filtro) {
        Pageable pageable = PageRequest.of(filtro.getPagina() - 1, filtro.getTamanioPagina()); // Spring empieza en 0
        return catastroActivoRepository.ListadoPaginadoCatastroActivo(filtro, pageable);
    }

    public MessageDTO modificarEstadoCatastroActivo(CatastroEstadoRequestDTO request) {
        CatastroActivoEntity catastro = catastroActivoRepository.findById(request.getCatastroId())
                .orElseThrow(() -> new EntityNotFoundException("Catastro no encontrado"));

        MaestroEstadoEntity estadoCatastro = jpaMaestroEstadoRepository
                .findByCodigoAndIdentificadorAndEpsIdAndEsEliminadoFalse(
                        request.getCodigoEstado(), "O006", request.getEpsId())
                .orElseThrow(() -> new EntityNotFoundException("Estado de catastro no encontrado"));

        // Validar si el código de catastro ya existe en otro registro
        boolean codigoExistente = catastroActivoRepository.existsByCodigoCatastroAndIdNot(
                request.getCodigoCatastro(), request.getCatastroId());

        catastro.setMaestroEstado(estadoCatastro);
        catastro.setCodigoCatastro(request.getCodigoCatastro());
        catastroActivoRepository.save(catastro);

        auditoriaService.registrarAuditoriaConTipoMaestro(
                Constantes.MODULO_CATASTROTECNICO,
                Constantes.ACCION_ACTUALIZACION,
                "Modificación estado catastro técnivo Nro: " + catastro.getNroCatastro(),
                "",
                "",
                "");

        String mensaje;
        if (codigoExistente) {
            mensaje = "El catastro N° " + catastro.getNroCatastro() +
                    " fue modificado con éxito, pero el código de catastro ya existe en otro registro.";
        } else {
            mensaje = "El catastro N° " + catastro.getNroCatastro() + " fue modificado con éxito.";
        }

        return new MessageDTO(mensaje);
    }

    public DatosActivosCatastroDTO obtenerDatosCatastro(CatastroEstadoRequestDTO filtro) {
        List<Object[]> datosCombinados = catastroActivoRepository.verDatosCatastroActivo(filtro.getCatastroId());

        if (datosCombinados.isEmpty()) {
            throw new EntityNotFoundException("No se encontraron datos para el ID proporcionado.");
        }

        Object[] registro = datosCombinados.get(0);

        Double latitud = ((BigDecimal) registro[2]).doubleValue();
        Double longitud = ((BigDecimal) registro[3]).doubleValue() ;
        Double longitudActivo = registro[33] != null ? ((BigDecimal) registro[33]).doubleValue() : null;
        LocalDateTime fechaIntervencion = ((Timestamp) registro[8]).toLocalDateTime();
        UTMDatosDTO utm = convertidorUTM(latitud, longitud);

        return new DatosActivosCatastroDTO(
                (String) registro[0], // tipoActivo
                (String) registro[1], // descripcion
                latitud, // latitud
                longitud, // longitud
                (String) registro[4], // direccion
                (String) registro[5], // referencia
                (String) registro[6], // sectorOperacional
                (String) registro[7], // activoOrigen
                fechaIntervencion, // fechaIntervencion
                (String) registro[9], // codigoCatastro
                (String) registro[10], // diametro1
                (String) registro[11], // diametro2
                (String) registro[12], // profundidad
                (String) registro[13], // material
                (String) registro[14], // clase
                (String) registro[15], // estado
                (String) registro[16], // emboquillado
                (String) registro[17], // vueltasTotales
                (String) registro[18], // vueltasAbierta
                (String) registro[19], // emplazamiento
                (String) registro[20], // operatividad
                (String) registro[21], // presionUp
                (String) registro[22], // presionDown
                (String) registro[23], // nroOrden
                (String) registro[24], // estadoCatastro
                (String) registro[25], // colorEstado
                (String) registro[26], // nroCatastro
                (String) registro[27], // unidadDiametro1
                (String) registro[28], // unidadDiametro2
                (String) registro[29], // descDiametro1
                (String) registro[30], // descDiametro2
                (String) registro[31], // descClase
                (Integer) registro[32], // idActivo
                longitudActivo, // longitudActivo
                (String) registro[34], // tipoCatastro
                (String) registro[35], // pavimento
                utm // UTM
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

    public AdjuntoCatastroActivoResponseDTO consultarAdjuntosPorCatastroActivo(CatastroEstadoRequestDTO filtro) {
        AdjuntoCatastroActivoResponseDTO response = new AdjuntoCatastroActivoResponseDTO();
        response.setCatastroId(filtro.getCatastroId());

        // Buscar adjuntos no eliminados asociados al CatastroActivo
        List<AdjuntoCatastroActivosOrdenTrabajoEntity> adjuntos = adjuntoCatastroActivosOrdenTrabajoRepository
                .findByCatastroActivo_IdAndEsEliminadoFalse(filtro.getCatastroId());

        if (adjuntos.isEmpty()) {
            return response;
        }

        // Se puede obtener activoId y nroCatastro desde el primer adjunto si está
        // presente
        AdjuntoCatastroActivosOrdenTrabajoEntity primerAdjunto = adjuntos.get(0);
        if (primerAdjunto.getCatastroActivo() != null) {
            response.setActivoId(primerAdjunto.getCatastroActivo().getId());
            response.setNroCatastro(primerAdjunto.getCatastroActivo().getNroCatastro());
        }

        List<ArchivoAdjuntoResponseDTO> imagenesBase64 = adjuntos.stream()
                .map(adj -> {
                    try {
                        ArchivoAdjuntoResponseDTO dto = new ArchivoAdjuntoResponseDTO();
                        dto.setId(adj.getId());
                        dto.setNombreArchivo(adj.getArchivo());
                        dto.setNombreOriginalArchivo(adj.getArchivo());

                        String base64 = ftpService.downloadFileAsBase64(ftpPathEvidencias, adj.getArchivo());
                        dto.setArchivoBase64(base64);

                        return dto;
                    } catch (IOException e) {
                        log.error("Error descargando archivo '{}' del FTP", adj.getArchivo(), e);
                        return null;
                    }
                })
                .filter(Objects::nonNull)
                .toList();

        response.setArchivosAdjuntos(imagenesBase64);

        if (imagenesBase64.isEmpty()) {
            response.setArchivosAdjuntos(null); // para mantener consistencia
        }

        return response;
    }

}
