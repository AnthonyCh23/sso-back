package org.core.otass.application.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.core.otass.application.dto.CuadrillaListadoFiltroRequestDTO;
import org.core.otass.application.dto.ListaCalendarioCuadrillaDTO;
import org.core.otass.application.dto.ListadoCuadrillaDTO;
import org.core.otass.application.dto.ListadoCuadrillaPersonalDTO;
import org.core.otass.application.dto.ListadoCuadrillaSimpleDTO;
import org.core.otass.application.dto.MiembroCuadrillaDTO;
import org.core.otass.application.dto.OrdenRutaDTO;
import org.core.otass.application.dto.mantenimiento.ListarMantenimientoCuadrillaDTO;
import org.core.otass.application.dto.mantenimiento.MantenimientoCuadrillaFiltroRequestDTO;
import org.core.otass.infrastructure.persistence.repository.JpaListadoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaOrdenTrabajoCuadrillaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaPersonalCuadrillaRepository;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class ListadoCuadrillaService {
    private final JpaListadoCuadrillaRepository repository;
    private final JpaOrdenTrabajoCuadrillaRepository ordenTrabajoCuadrillaRepository;
    private final JpaPersonalCuadrillaRepository personalCuadrillaRepository;

    public List<ListadoCuadrillaSimpleDTO> obtenerListadoCuadrillasSimple(Integer epsId) {
        return repository.obtenerListadoCuadrillaConFiltros(epsId, null, null, null, null, null);
    }

    public List<ListaCalendarioCuadrillaDTO> obtenerListaCalendarioCuadrilla(Integer epsId) {
        return ordenTrabajoCuadrillaRepository.listaCalendarioCuadrilla(epsId);
    }

    public List<ListadoCuadrillaDTO> obtenerListadoCuadrillas(Integer epsId) {
        List<ListadoCuadrillaSimpleDTO> simples = repository.obtenerListadoCuadrilla(epsId);
        List<ListadoCuadrillaDTO> resultado = new ArrayList<>();
    
        for (ListadoCuadrillaSimpleDTO simple : simples) {
            List<OrdenRutaDTO> ordenes = ordenTrabajoCuadrillaRepository.obtenerOrdenesPorCuadrilla(simple.idCuadrilla());
    
            resultado.add(new ListadoCuadrillaDTO(
                simple.idCuadrilla(),
                simple.cuadrilla(),
                simple.encargado(),
                simple.tipoCuadrilla(),
                simple.color(),
                simple.rgbColor(),
                simple.icono(),
                simple.tipoMovilidad(),
                ordenes
            ));
        }
        return resultado;
    }

    
    public List<ListadoCuadrillaPersonalDTO> listarPorFiltros(CuadrillaListadoFiltroRequestDTO request) {
            List<ListadoCuadrillaSimpleDTO> simples = repository.obtenerListadoCuadrillaConFiltrosList(
                request.getEpsId(),
                request.getTipoCuandrillaId(),
                request.getTipoOrdenId(),
                request.getTipoVehiculoId(),
                request.getCuadrillaId(),
                request.getPersonalId()
            );

            List<ListadoCuadrillaPersonalDTO> resultado = new ArrayList<>();

            for (ListadoCuadrillaSimpleDTO simple : simples) {
                // 🚀 Aquí usamos tu nuevo query
                List<MiembroCuadrillaDTO> miembros = personalCuadrillaRepository
                    .obtenerMiembrosPorCuadrilla(simple.idCuadrilla());

                resultado.add(new ListadoCuadrillaPersonalDTO(
                    simple.idCuadrilla(),
                    simple.cuadrilla(),
                    simple.encargado(),
                    simple.tipoCuadrilla(),
                    simple.color(),
                    simple.rgbColor(),
                    simple.icono(),
                    simple.tipoMovilidad(),
                    miembros
                ));
            }

            return resultado;
    }


    public Page<ListadoCuadrillaDTO> listarPorFiltrosPaginado(CuadrillaListadoFiltroRequestDTO request) {

        Pageable pageable = PageRequest.of(request.getPagina() - 1, request.getTamanioPagina());
        Page<ListadoCuadrillaSimpleDTO> simples = repository.obtenerListadoCuadrillaConFiltrosPaginado(
            request.getEpsId(),
            request.getTipoCuandrillaId(),
            request.getTipoOrdenId(),
            request.getTipoVehiculoId(),
            request.getCuadrillaId(),
            request.getPersonalId(),
            pageable);

        List<ListadoCuadrillaDTO> resultado = new ArrayList<>();
        LocalDateTime inicioDia = LocalDate.now().atStartOfDay();
        LocalDateTime finDia = inicioDia.plusDays(1).minusNanos(1);
        for (ListadoCuadrillaSimpleDTO simple : simples) {
            Integer idCuadrilla = simple.idCuadrilla();
            Integer tipoOrdenId = request.getTipoOrdenId();

            List<OrdenRutaDTO> ordenesPorFecha = ordenTrabajoCuadrillaRepository
                .obtenerOrdenesPorFechaConFiltro(idCuadrilla, tipoOrdenId, inicioDia, finDia);

            List<OrdenRutaDTO> ordenesPorEstado = ordenTrabajoCuadrillaRepository
                .obtenerOrdenesPorEstadoConFiltro(idCuadrilla, tipoOrdenId, inicioDia, finDia);

            List<OrdenRutaDTO> todasOrdenes = Stream.concat(ordenesPorFecha.stream(), ordenesPorEstado.stream())
                .distinct()
                .sorted(Comparator.comparing(OrdenRutaDTO::getFechaCreacion))
                .collect(Collectors.toList());

            resultado.add(new ListadoCuadrillaDTO(
                simple.idCuadrilla(),
                simple.cuadrilla(),
                simple.encargado(),
                simple.tipoCuadrilla(),
                simple.color(),
                simple.rgbColor(),
                simple.icono(),
                simple.tipoMovilidad(),
                todasOrdenes
            ));
        }
        return new PageImpl<>(resultado, pageable, simples.getTotalElements());
    }

    public Page<ListarMantenimientoCuadrillaDTO> listarParaMantenimientoPorFiltrosPaginado(MantenimientoCuadrillaFiltroRequestDTO request) {

        Pageable pageable = PageRequest.of(request.getPagina() - 1, request.getTamanioPagina());

        Page<ListarMantenimientoCuadrillaDTO> mantenimientos = repository.obtenerListadoMantenimientoCuadrillaConFiltrosPaginado(
            request.getEpsId(),
            request.getTipoCuandrillaId(),
            request.getCuadrillaId(),
            request.getPersonalId(),
            pageable);

        return new PageImpl<>(mantenimientos.toList(), pageable, mantenimientos.getTotalElements());
    }

}
