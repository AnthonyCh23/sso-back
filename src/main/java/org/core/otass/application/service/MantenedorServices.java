package org.core.otass.application.service;
import org.core.otass.application.dto.MaestroTipoResponseDTO;

import java.util.List;

import org.core.otass.application.dto.MaestroEstadoResponseDTO;
import org.core.otass.application.dto.EventoResponseDTO;
import org.core.otass.application.dto.ListaIconoDTO;
import org.core.otass.application.dto.PlacaResponseDTO;
import org.core.otass.application.dto.ServicioResponseDTO;
import org.core.otass.application.dto.TipoServicioResponseDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.ColorEntity;
import org.core.otass.infrastructure.persistence.entity.EpsEntity;
import org.core.otass.infrastructure.persistence.entity.IconoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroTipoEntity;
import org.core.otass.infrastructure.persistence.entity.MaestroEstadoEntity;
import org.core.otass.infrastructure.persistence.entity.EventoEntity;
import org.core.otass.infrastructure.persistence.entity.FormularioEntity;
import org.core.otass.infrastructure.persistence.entity.PlacaEntity;
import org.core.otass.infrastructure.persistence.entity.ServicioEntity;
import org.core.otass.infrastructure.persistence.entity.TipoServicioEntity;
import org.core.otass.infrastructure.persistence.entity.ModoServicioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaColorRepository;
import org.core.otass.infrastructure.persistence.repository.JpaIconoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroTipoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaMaestroEstadoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaEventoRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPlacaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaTipoServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaModoServicioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaFormularioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MantenedorServices {
    private final JpaMaestroTipoRepository jpaMaestroTipoRepository;
    private final JpaIconoRepository iconoRepository;
    private final JpaColorRepository colorRepository;
    private final JpaMaestroEstadoRepository jpaMaestroEstadoRepository;
    private final JpaEventoRepository jpaEventoRepository;
    private final JpaPlacaRepository jpaPlacaRepository;
    private final JpaServicioRepository jpaServicioRepository;
    private final JpaTipoServicioRepository tipoServicioRepository;
    private final JpaModoServicioRepository modoServicioRepository;
    private final JpaFormularioRepository jpaFormularioRepository;

    //MAESTRO TIPO
    public Page<MaestroTipoResponseDTO> buscarMaestroTiposOpcionalPaginado(
    Integer epsId,
    String identificador,
    String codigo,
    int page,
    int size
) {
    Pageable pageable = PageRequest.of(page, size);
    return jpaMaestroTipoRepository.buscarTiposOpcionalPaginado(
        epsId != null && epsId != 0 ? epsId : null,
        (identificador != null && !identificador.isEmpty()) ? identificador : null,
        (codigo != null && !codigo.isEmpty()) ? codigo : null,
        pageable
    );
}

    // CREAR
    public MaestroTipoResponseDTO crearMaestroTipo(MaestroTipoResponseDTO dto) {
        MaestroTipoEntity entity = new MaestroTipoEntity();
        entity.setNombre(dto.nombre());
        entity.setCodigo(dto.codigo());
        entity.setDescripcion(dto.descripcion());
        entity.setIdentificador(dto.identificador());
        entity.setEpsId(dto.epsId());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(java.time.LocalDateTime.now());

        // Asignar icono si el ID viene en el DTO
        if (dto.iconoId() != null) {
            IconoEntity icono = iconoRepository.findById(dto.iconoId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.ICONO_NO_ENCONTRADO));
            entity.setIcono(icono);
        }

        // Asignar color si el ID viene en el DTO
        if (dto.colorId() != null) {
            ColorEntity color = colorRepository.findById(dto.colorId())
                .orElseThrow(() -> new EntityNotFoundException("Color no encontrado"));
            entity.setColorId(color);
        }

        MaestroTipoEntity guardado = jpaMaestroTipoRepository.save(entity);

        return new MaestroTipoResponseDTO(
            guardado.getId(),
            guardado.getEpsId(),
            guardado.getNombre(),
            guardado.getCodigo(),   
            guardado.getDescripcion(),
            guardado.getIdentificador(),    
            guardado.getEsEliminado(),
            guardado.getFechaCreacion(),
            guardado.getFechaModificacion(),
            guardado.getIcono() != null ? guardado.getIcono().getNombre() : null,
            guardado.getIcono() != null ? guardado.getIcono().getId() : null,
            guardado.getColorId() != null ? guardado.getColorId().getId() : null,
            guardado.getColorId() != null ? guardado.getColorId().getNombre() : null,
            guardado.getColorId() != null ? guardado.getColorId().getRgb() : null
        );
    }

    // ACTUALIZAR
    public MaestroTipoResponseDTO actualizarMaestroTipo(Integer id, MaestroTipoResponseDTO dto) {
        MaestroTipoEntity entity = jpaMaestroTipoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("MaestroTipo no encontrado"));

        if (dto.nombre() != null) entity.setNombre(dto.nombre());
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.descripcion() != null) entity.setDescripcion(dto.descripcion());
        if (dto.identificador() != null) entity.setIdentificador(dto.identificador());
        if (dto.epsId() != null) entity.setEpsId(dto.epsId());
        entity.setFechaModificacion(java.time.LocalDateTime.now());

        // Actualiza icono solo si el ID viene en el DTO
        if (dto.iconoId() != null) {
            IconoEntity icono = iconoRepository.findById(dto.iconoId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.ICONO_NO_ENCONTRADO));
            entity.setIcono(icono);
        }

        // Actualiza color solo si el ID viene en el DTO
        if (dto.colorId() != null) {
            ColorEntity color = colorRepository.findById(dto.colorId())
                .orElseThrow(() -> new EntityNotFoundException("Color no encontrado"));
            entity.setColorId(color);
        }

        MaestroTipoEntity actualizado = jpaMaestroTipoRepository.save(entity);

        return new MaestroTipoResponseDTO(
            actualizado.getId(),
            actualizado.getEpsId(),
            actualizado.getNombre(),
            actualizado.getCodigo(),
            actualizado.getDescripcion(),
            actualizado.getIdentificador(),
            actualizado.getEsEliminado(),
            actualizado.getFechaCreacion(),
            actualizado.getFechaModificacion(),
            actualizado.getIcono() != null ? actualizado.getIcono().getNombre() : null,
            actualizado.getIcono() != null ? actualizado.getIcono().getId() : null,
            actualizado.getColorId() != null ? actualizado.getColorId().getId() : null,
            actualizado.getColorId() != null ? actualizado.getColorId().getNombre() : null,
            actualizado.getColorId() != null ? actualizado.getColorId().getRgb() : null
        );
    }

    // ELIMINAR
    public void eliminarMaestroTipo(Integer id) {
        MaestroTipoEntity entity = jpaMaestroTipoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("MaestroTipo no encontrado"));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        jpaMaestroTipoRepository.save(entity);
    }

    //MAESTRO ESTADO
    public Page<MaestroEstadoResponseDTO> buscarMaestroEstadosOpcionalPaginado(
        Integer epsId, String identificador, String codigo, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaMaestroEstadoRepository.buscarEstadosOpcionalPaginado(
            epsId != null && epsId != 0 ? epsId : null,
            (identificador != null && !identificador.isEmpty()) ? identificador : null,
            (codigo != null && !codigo.isEmpty()) ? codigo : null,
            pageable
        );
    }

    public MaestroEstadoResponseDTO crearMaestroEstado(MaestroEstadoResponseDTO dto) {
        MaestroEstadoEntity entity = new MaestroEstadoEntity();
        entity.setEpsId(dto.epsId());
        entity.setNombre(dto.nombre());
        entity.setCodigo(dto.codigo());
        entity.setDescripcion(dto.descripcion());
        entity.setColor(dto.color());
        entity.setSonido(dto.sonido());
        entity.setEsHabilitaReasignacion(dto.habilitaReasignacion());
        entity.setIdentificador(dto.identificador());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(java.time.LocalDateTime.now());

        MaestroEstadoEntity guardado = jpaMaestroEstadoRepository.save(entity);

        return new MaestroEstadoResponseDTO(
            guardado.getId(),
            guardado.getEpsId(),
            guardado.getNombre(),
            guardado.getCodigo(),
            guardado.getDescripcion(),
            guardado.getColor(),
            guardado.getSonido(),
            guardado.getEsHabilitaReasignacion(),
            guardado.getIdentificador(),
            guardado.getEsEliminado(),
            guardado.getFechaCreacion(),
            guardado.getFechaModificacion()
        );
    }

    public MaestroEstadoResponseDTO actualizarMaestroEstado(Integer id, MaestroEstadoResponseDTO dto) {
        MaestroEstadoEntity entity = jpaMaestroEstadoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("MaestroEstado no encontrado"));

        if (dto.epsId() != null) entity.setEpsId(dto.epsId());
        if (dto.nombre() != null) entity.setNombre(dto.nombre());
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.descripcion() != null) entity.setDescripcion(dto.descripcion());
        if (dto.color() != null) entity.setColor(dto.color());
        if (dto.sonido() != null) entity.setSonido(dto.sonido());
        if (dto.habilitaReasignacion() != null) entity.setEsHabilitaReasignacion(dto.habilitaReasignacion());
        if (dto.identificador() != null) entity.setIdentificador(dto.identificador());
        entity.setFechaModificacion(java.time.LocalDateTime.now());

        MaestroEstadoEntity actualizado = jpaMaestroEstadoRepository.save(entity);

        return new MaestroEstadoResponseDTO(
            actualizado.getId(),
            actualizado.getEpsId(),
            actualizado.getNombre(),
            actualizado.getCodigo(),
            actualizado.getDescripcion(),
            actualizado.getColor(),
            actualizado.getSonido(),
            actualizado.getEsHabilitaReasignacion(),
            actualizado.getIdentificador(),
            actualizado.getEsEliminado(),
            actualizado.getFechaCreacion(),
            actualizado.getFechaModificacion()
        );
    }

    public void eliminarMaestroEstado(Integer id) {
        MaestroEstadoEntity entity = jpaMaestroEstadoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("MaestroEstado no encontrado"));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        jpaMaestroEstadoRepository.save(entity);
    }
    //ICONO
    public List<ListaIconoDTO> listarIconosActivos(Integer epsId) {
        return iconoRepository.findByEsEliminadoFalse()
            .stream()
            .filter(icono -> epsId == null || icono.getEpsId().equals(epsId))
            .map(icono -> new ListaIconoDTO(
                icono.getId(),
                icono.getEpsId(),
                icono.getNombre(),
                icono.getCodigo(),
                icono.getLink(),
                icono.getDescripcion(),
                icono.getEsEliminado(),
                icono.getFechaCreacion(),
                icono.getFechaModificacion()
            ))
            .toList();
    }
    public Page<ListaIconoDTO> buscarIconosOpcionalPaginado(
        Integer epsId, String codigo, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return iconoRepository.buscarIconosOpcionalPaginado(
            epsId != null && epsId != 0 ? epsId : null,
            (codigo != null && !codigo.isEmpty()) ? codigo : null,
            pageable
        );
    }
    // CREAR
    public ListaIconoDTO crearIcono(ListaIconoDTO dto) {
        IconoEntity entity = new IconoEntity();
        entity.setEpsId(dto.epsId());
        entity.setNombre(dto.nombre());
        entity.setCodigo(dto.codigo());
        entity.setLink(dto.link());
        entity.setDescripcion(dto.descripcion());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(java.time.LocalDateTime.now());

        IconoEntity guardado = iconoRepository.save(entity);

        return new ListaIconoDTO(
            guardado.getId(),
            guardado.getEpsId(),
            guardado.getNombre(),
            guardado.getCodigo(),
            guardado.getLink(),
            guardado.getDescripcion(),
            guardado.getEsEliminado(),
            guardado.getFechaCreacion(),
            guardado.getFechaModificacion()
        );
    }
    // ACTUALIZAR
    public ListaIconoDTO actualizarIcono(Integer id, ListaIconoDTO dto) {
        IconoEntity entity = iconoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(Constantes.ICONO_NO_ENCONTRADO));

        if (dto.epsId() != null) entity.setEpsId(dto.epsId());
        if (dto.nombre() != null) entity.setNombre(dto.nombre());
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.link() != null) entity.setLink(dto.link());
        if (dto.descripcion() != null) entity.setDescripcion(dto.descripcion());
        entity.setFechaModificacion(java.time.LocalDateTime.now());

        IconoEntity actualizado = iconoRepository.save(entity);

        return new ListaIconoDTO(
            actualizado.getId(),
            actualizado.getEpsId(),
            actualizado.getNombre(),
            actualizado.getCodigo(),
            actualizado.getLink(),
            actualizado.getDescripcion(),
            actualizado.getEsEliminado(),
            actualizado.getFechaCreacion(),
            actualizado.getFechaModificacion()
        );
    }
    // ELIMINAR LÓGICO
    public void eliminarIcono(Integer id) {
        IconoEntity entity = iconoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(Constantes.ICONO_NO_ENCONTRADO));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        iconoRepository.save(entity);
    }
    
    //Evento
    public Page<EventoResponseDTO> buscarEventosOpcionalPaginado(
    Integer epsId, String identificador, String codigo, int page, int size
) {
    Pageable pageable = PageRequest.of(page, size);
    return jpaEventoRepository.buscarEventosOpcionalPaginado(
        epsId != null && epsId != 0 ? epsId : null,
        (identificador != null && !identificador.isEmpty()) ? identificador : null,
        (codigo != null && !codigo.isEmpty()) ? codigo : null,
        pageable
    );
}

    public EventoResponseDTO crearEvento(EventoResponseDTO dto) {
        EventoEntity entity = new EventoEntity();
        entity.setEps(new EpsEntity(dto.epsId()));
        entity.setNombre(dto.nombre());
        entity.setCodigo(dto.codigo());
        entity.setDescripcion(dto.descripcion());
        entity.setIdentificador(dto.identificador());
        entity.setTipoAlarma(dto.maestroTipoId() != null ? new MaestroTipoEntity(dto.maestroTipoId()) : null);
        entity.setHabilitaCambioEstado(dto.habilitaCambioEstado());
        entity.setEsEliminado(false);
        entity.setFeachaCreacion(java.time.LocalDateTime.now());

        EventoEntity guardado = jpaEventoRepository.save(entity);

        return new EventoResponseDTO(
            guardado.getId(),
            guardado.getEps().getId(),
            guardado.getNombre(),
            guardado.getCodigo(),
            guardado.getDescripcion(),
            guardado.getIdentificador(),
            guardado.getTipoAlarma() != null ? guardado.getTipoAlarma().getId() : null,
            guardado.getHabilitaCambioEstado(),
            guardado.getEsEliminado(),
            guardado.getFeachaCreacion(),
            guardado.getFechaModificacion()
        );
    }

    public EventoResponseDTO actualizarEvento(Integer id, EventoResponseDTO dto) {
        EventoEntity entity = jpaEventoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));

        if (dto.epsId() != null) entity.setEps(new EpsEntity(dto.epsId()));
        if (dto.nombre() != null) entity.setNombre(dto.nombre());
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.descripcion() != null) entity.setDescripcion(dto.descripcion());
        if (dto.identificador() != null) entity.setIdentificador(dto.identificador());
        if (dto.maestroTipoId() != null) entity.setTipoAlarma(new MaestroTipoEntity(dto.maestroTipoId()));
        if (dto.habilitaCambioEstado() != null) entity.setHabilitaCambioEstado(dto.habilitaCambioEstado());
        entity.setFechaModificacion(java.time.LocalDateTime.now());

        EventoEntity actualizado = jpaEventoRepository.save(entity);

        return new EventoResponseDTO(
            actualizado.getId(),
            actualizado.getEps().getId(),
            actualizado.getNombre(),
            actualizado.getCodigo(),
            actualizado.getDescripcion(),
            actualizado.getIdentificador(),
            actualizado.getTipoAlarma() != null ? actualizado.getTipoAlarma().getId() : null,
            actualizado.getHabilitaCambioEstado(),
            actualizado.getEsEliminado(),
            actualizado.getFeachaCreacion(),
            actualizado.getFechaModificacion()
        );
    }

    public void eliminarEvento(Integer id) {
        EventoEntity entity = jpaEventoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        jpaEventoRepository.save(entity);
    }

    // PLACA
    public Page<PlacaResponseDTO> buscarPlacasOpcionalPaginado(
        Integer epsId, String codigo, Integer tipoVehiculoId, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaPlacaRepository.buscarPlacasOpcionalPaginado(
            epsId != null && epsId != 0 ? epsId : null,
            (codigo != null && !codigo.isEmpty()) ? codigo : null,
            tipoVehiculoId != null && tipoVehiculoId != 0 ? tipoVehiculoId : null,
            pageable
        );
    }

    public PlacaResponseDTO crearPlaca(PlacaResponseDTO dto) {
        PlacaEntity entity = new PlacaEntity();
        entity.setEps(new EpsEntity(dto.epsId()));
        entity.setCodigo(dto.codigo());
        entity.setTipoVehiculo(dto.tipoVehiculoId() != null ? new MaestroTipoEntity(dto.tipoVehiculoId()) : null);
        entity.setEsEliminado(false);
        entity.setFechaCreacion(java.time.LocalDateTime.now());

        PlacaEntity guardado = jpaPlacaRepository.save(entity);

        return new PlacaResponseDTO(
            guardado.getId(),
            guardado.getEps().getId(),
            guardado.getCodigo(),
            guardado.getTipoVehiculo() != null ? guardado.getTipoVehiculo().getId() : null,
            guardado.getEsEliminado(),
            guardado.getFechaCreacion(),
            guardado.getFechaModificacion()
        );
    }

    public PlacaResponseDTO actualizarPlaca(Integer id, PlacaResponseDTO dto) {
        PlacaEntity entity = jpaPlacaRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Placa no encontrada"));

        if (dto.epsId() != null) entity.setEps(new EpsEntity(dto.epsId()));
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.tipoVehiculoId() != null) entity.setTipoVehiculo(new MaestroTipoEntity(dto.tipoVehiculoId()));
        entity.setFechaModificacion(java.time.LocalDateTime.now());

        PlacaEntity actualizado = jpaPlacaRepository.save(entity);

        return new PlacaResponseDTO(
            actualizado.getId(),
            actualizado.getEps().getId(),
            actualizado.getCodigo(),
            actualizado.getTipoVehiculo() != null ? actualizado.getTipoVehiculo().getId() : null,
            actualizado.getEsEliminado(),
            actualizado.getFechaCreacion(),
            actualizado.getFechaModificacion()
        );
    }

    public void eliminarPlaca(Integer id) {
        PlacaEntity entity = jpaPlacaRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Placa no encontrada"));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        jpaPlacaRepository.save(entity);
    }
    
    // SERVICIO
    public Page<ServicioResponseDTO> buscarServiciosOpcionalPaginado(
        Integer tipoServicioId, Integer modoServicioId, String codigo, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return jpaServicioRepository.buscarServiciosOpcionalPaginado(
            tipoServicioId != null && tipoServicioId != 0 ? tipoServicioId : null,
            modoServicioId != null && modoServicioId != 0 ? modoServicioId : null,
            (codigo != null && !codigo.isEmpty()) ? codigo : null,
            pageable
        );
    }

    public ServicioResponseDTO crearServicio(ServicioResponseDTO dto) {
        ServicioEntity entity = new ServicioEntity();
        // Buscar y asignar TipoServicio
        TipoServicioEntity tipoServicio = tipoServicioRepository.findById(dto.tipoServicioId())
            .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));
        entity.setTipoServicio(tipoServicio);

        // Buscar y asignar ModoServicio si viene en el DTO
        if (dto.modoServicioId() != null) {
            ModoServicioEntity modoServicio = modoServicioRepository.findById(dto.modoServicioId())
                .orElseThrow(() -> new EntityNotFoundException("ModoServicio no encontrado"));
            entity.setModoServicio(modoServicio);
        }
        entity.setNombre(dto.nombre());
        entity.setCodigo(dto.codigo());
        entity.setDescripcion(dto.descripcion());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(java.time.LocalDateTime.now());

        ServicioEntity guardado = jpaServicioRepository.save(entity);

        return new ServicioResponseDTO(
            guardado.getId(),
            guardado.getTipoServicio().getId(),
            guardado.getModoServicio() != null ? guardado.getModoServicio().getId() : null,
            guardado.getModoServicio() != null ? guardado.getModoServicio().getNombre() : null,
            guardado.getNombre(),
            guardado.getCodigo(),
            guardado.getDescripcion(),
            guardado.getEsEliminado(),
            guardado.getFechaCreacion(),
            guardado.getFechaModificacion()
        );
    }

    public ServicioResponseDTO actualizarServicio(Integer id, ServicioResponseDTO dto) {
        ServicioEntity entity = jpaServicioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Servicio no encontrado"));

        // Actualizar TipoServicio si viene en el DTO
        if (dto.tipoServicioId() != null) {
            TipoServicioEntity tipoServicio = tipoServicioRepository.findById(dto.tipoServicioId())
                .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));
            entity.setTipoServicio(tipoServicio);
        }

        // Actualizar ModoServicio si viene en el DTO
        if (dto.modoServicioId() != null) {
            ModoServicioEntity modoServicio = modoServicioRepository.findById(dto.modoServicioId())
                .orElseThrow(() -> new EntityNotFoundException("ModoServicio no encontrado"));
            entity.setModoServicio(modoServicio);
        }

        if (dto.nombre() != null) entity.setNombre(dto.nombre());
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.descripcion() != null) entity.setDescripcion(dto.descripcion());
        entity.setFechaModificacion(java.time.LocalDateTime.now());

        ServicioEntity actualizado = jpaServicioRepository.save(entity);

        return new ServicioResponseDTO(
            actualizado.getId(),
            actualizado.getTipoServicio().getId(),
            actualizado.getModoServicio() != null ? actualizado.getModoServicio().getId() : null,
            actualizado.getModoServicio() != null ? actualizado.getModoServicio().getNombre() : null,
            actualizado.getNombre(),
            actualizado.getCodigo(),
            actualizado.getDescripcion(),
            actualizado.getEsEliminado(),
            actualizado.getFechaCreacion(),
            actualizado.getFechaModificacion()
        );
    }

    public void eliminarServicio(Integer id) {
        ServicioEntity entity = jpaServicioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Servicio no encontrado"));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        jpaServicioRepository.save(entity);
    }

    //TIPO SERVICIO
    public Page<TipoServicioResponseDTO> buscarTipoServiciosOpcionalPaginado(
        Integer epsId, Integer tipoCuadrillaId, Integer formulario, String codigo, int page, int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        return tipoServicioRepository.buscarTipoServiciosOpcionalPaginado(
            epsId,
            tipoCuadrillaId != null && tipoCuadrillaId != 0 ? tipoCuadrillaId : null,
            formulario != null && formulario != 0 ? formulario : null,
            (codigo != null && !codigo.isEmpty()) ? codigo : null,
            pageable
        );
    }

    public TipoServicioResponseDTO crearTipoServicio(TipoServicioResponseDTO dto) {
        TipoServicioEntity entity = new TipoServicioEntity();

        // Buscar y asignar EPS
        EpsEntity eps = new EpsEntity(dto.epsId());
        entity.setEpsEntity(eps);

        // Buscar y asignar TipoCuadrilla si viene en el DTO
        if (dto.tipoCuadrillaId() != null) {
            MaestroTipoEntity tipoCuadrilla = jpaMaestroTipoRepository.findById(dto.tipoCuadrillaId())
                .orElseThrow(() -> new EntityNotFoundException("TipoCuadrilla no encontrada"));
            entity.setTipoCuadrilla(tipoCuadrilla);
        }

        // Buscar y asignar Formulario si viene en el DTO
        if (dto.formularioId() != null) {
            FormularioEntity formulario = jpaFormularioRepository.findById(dto.formularioId())
                .orElseThrow(() -> new EntityNotFoundException("Formulario no encontrado"));
            entity.setFormulario(formulario);
        }

        entity.setNombre(dto.nombre());
        entity.setCodigo(dto.codigo());
        entity.setDescripcion(dto.descripcion());
        entity.setFormato(dto.formato());
        entity.setEsEliminado(false);
        entity.setFechaCreacion(java.time.LocalDateTime.now());

        TipoServicioEntity guardado = tipoServicioRepository.save(entity);

        return new TipoServicioResponseDTO(
            guardado.getId(),
            guardado.getEpsEntity() != null ? guardado.getEpsEntity().getId() : null,
            guardado.getNombre(),
            guardado.getCodigo(),
            guardado.getDescripcion(),
            guardado.getTipoCuadrilla() != null ? guardado.getTipoCuadrilla().getId() : null,
            guardado.getFormato(),
             null ,
            guardado.getFormulario() != null ? guardado.getFormulario().getId() : null,
            guardado.getEsEliminado(),
            guardado.getFechaCreacion(),
            guardado.getFechaModificacion()
        );
    }

    public TipoServicioResponseDTO actualizarTipoServicio(Integer id, TipoServicioResponseDTO dto) {
        TipoServicioEntity entity = tipoServicioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));

        if (dto.epsId() != null) entity.setEpsEntity(new EpsEntity(dto.epsId()));
        if (dto.nombre() != null) entity.setNombre(dto.nombre());
        if (dto.codigo() != null) entity.setCodigo(dto.codigo());
        if (dto.descripcion() != null) entity.setDescripcion(dto.descripcion());
        if (dto.formato() != null) entity.setFormato(dto.formato());

        // Validar y asignar TipoCuadrilla si viene en el DTO
        if (dto.tipoCuadrillaId() != null) {
            MaestroTipoEntity tipoCuadrilla = jpaMaestroTipoRepository.findById(dto.tipoCuadrillaId())
                .orElseThrow(() -> new EntityNotFoundException("TipoCuadrilla no encontrada"));
            entity.setTipoCuadrilla(tipoCuadrilla);
        }

        // Validar y asignar Formulario si viene en el DTO
        if (dto.formularioId() != null) {
            FormularioEntity formulario = jpaFormularioRepository.findById(dto.formularioId())
                .orElseThrow(() -> new EntityNotFoundException("Formulario no encontrado"));
            entity.setFormulario(formulario);
        }

        entity.setFechaModificacion(java.time.LocalDateTime.now());

        TipoServicioEntity actualizado = tipoServicioRepository.save(entity);

        return new TipoServicioResponseDTO(
            actualizado.getId(),
            actualizado.getEpsEntity() != null ? actualizado.getEpsEntity().getId() : null,
            actualizado.getNombre(),
            actualizado.getCodigo(),
            actualizado.getDescripcion(),
            actualizado.getTipoCuadrilla() != null ? actualizado.getTipoCuadrilla().getId() : null,
            actualizado.getFormato(),
                null ,
            actualizado.getFormulario() != null ? actualizado.getFormulario().getId() : null,
            actualizado.getEsEliminado(),
            actualizado.getFechaCreacion(),
            actualizado.getFechaModificacion()
        );
    }

    public void eliminarTipoServicio(Integer id) {
        TipoServicioEntity entity = tipoServicioRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException(Constantes.TIPO_SERVICIO_NO_ENCONTRADO_ID));
        entity.setEsEliminado(true);
        entity.setFechaModificacion(java.time.LocalDateTime.now());
        tipoServicioRepository.save(entity);
    }
}
