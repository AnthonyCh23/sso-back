package org.core.otass.application.service;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.core.otass.application.dto.AsociarEmpresaUsuRequestDTO;
import org.core.otass.application.dto.EmpresaporSistemaDTO;
import org.core.otass.application.dto.ListarUsuariosSistemaDTO;

import org.core.otass.application.dto.SistemaUsuarioListadoDTO;

import org.core.otass.application.dto.UsuariosporSistemaRequestDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.application.util.LogAuditoriaJson;
import org.core.otass.infrastructure.persistence.entity.SistemaEntity;
import org.core.otass.infrastructure.persistence.entity.SistemaUsuarioEntity;
import org.core.otass.infrastructure.persistence.entity.UsuarioEntity;
import org.core.otass.infrastructure.persistence.repository.JpaSistemaRepository;
import org.core.otass.infrastructure.persistence.repository.JpaSistemaUsuarioRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
@Service
@RequiredArgsConstructor
@Slf4j
public class SistemasUsuarioService {
    
    private final JpaSistemaUsuarioRepository jpaSistemaUsuarioRepository;
    private final JpaSistemaRepository sistemaRepository;
    private final LogAuditoriaSeguridadService auditoriaService;
    private final JpaUsuarioRepository usuarioRepository;

    public List<SistemaUsuarioListadoDTO> listarSistemaporUsuario(Integer epsId, Integer usuarioId) {
        return jpaSistemaUsuarioRepository.obtenerListaSistemaUsuario(epsId,usuarioId);
    }
    
   public List<SistemaUsuarioListadoDTO> obtenerSistemas(Integer epsId, Integer usuarioId) {
        return jpaSistemaUsuarioRepository.obtenerSistemas(epsId,usuarioId);
    }
 
    public int asocEmpresaUsuario(AsociarEmpresaUsuRequestDTO requestEd) {
       
        // Obtenemos el usuario
        UsuarioEntity usuario = usuarioRepository.findById(requestEd.getUsuarioId())
            .orElseThrow(() -> new EntityNotFoundException("No se encontro el usuario ID: " + requestEd.getUsuarioId()));

        // Campos a recuperar
        List<String> campos = List.of("id", "nombre", "descripcion", "codigo");

        // Obtenemos las asociaciones anteriores
        List<SistemaUsuarioEntity> asociacionesAnteriores = jpaSistemaUsuarioRepository.findByEpsIdAndUsuarioIdAndEsEliminadoFalse(
            requestEd.getEmpresaId(),
            requestEd.getUsuarioId()
        ).orElse(List.of());

        String valorAnterior = "";
        List<SistemaEntity> listaSistemasAnteriores = new ArrayList<>();
        if (!asociacionesAnteriores.isEmpty()) {
            for (SistemaUsuarioEntity entity : asociacionesAnteriores) {
                sistemaRepository.findById(entity.getSistemaId()).ifPresent(listaSistemasAnteriores::add);
            }
            valorAnterior = LogAuditoriaJson.extraerListaCamposComoJson(listaSistemasAnteriores, campos);
        }

        // Logica de asociacion
        Integer resultado = 0;
        for (EmpresaporSistemaDTO epsEntrada : requestEd.getLstSistemaporUsuario()) {

           try {
                
            if(epsEntrada.getEstadoReg() == 1) {
                SistemaUsuarioEntity epsporSistemaReg = new SistemaUsuarioEntity();
                epsporSistemaReg.setEpsId(requestEd.getEmpresaId());
                epsporSistemaReg.setSistemaId(epsEntrada.getSistemaId());
                epsporSistemaReg.setEsEliminado(epsEntrada.getEsEliminado());
                epsporSistemaReg.setUsuarioId(requestEd.getUsuarioId());
                epsporSistemaReg.setUsuarioRegistraId(requestEd.getUsuarioReg());
                epsporSistemaReg.setFechaCreacion(LocalDateTime.now());
                jpaSistemaUsuarioRepository.save(epsporSistemaReg);
              } else {
                SistemaUsuarioEntity epsporSistemaEdit = jpaSistemaUsuarioRepository.findById(epsEntrada.getEpsUsuarioId())
                    .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con ID: " + epsEntrada.getEpsUsuarioId()));
                epsporSistemaEdit.setEsEliminado(epsEntrada.getEsEliminado());
                epsporSistemaEdit.setFechaModificacion(LocalDateTime.now());
                epsporSistemaEdit.setUsuarioModificaId(requestEd.getUsuarioReg());
                jpaSistemaUsuarioRepository.save(epsporSistemaEdit);
             }

             resultado ++;
             
            } catch (Exception e) {
                log.error("Error procesando registro", e);
            }
        }

        // Obtenemos las nuevas asociaciones
        List<SistemaUsuarioEntity> asociacionesNuevas = jpaSistemaUsuarioRepository.findByEpsIdAndUsuarioIdAndEsEliminadoFalse(
            requestEd.getEmpresaId(),
            requestEd.getUsuarioId()
        ).orElse(List.of());

        String valorNuevo = "";
        List<SistemaEntity> listaSistemasNuevos = new ArrayList<>();
        if (!asociacionesNuevas.isEmpty()) {
            for (SistemaUsuarioEntity entity : asociacionesNuevas) {
                sistemaRepository.findById(entity.getSistemaId()).ifPresent(listaSistemasNuevos::add);
            }
            valorNuevo = LogAuditoriaJson.extraerListaCamposComoJson(listaSistemasNuevos, campos);
        }
        
        auditoriaService.registrarAuditoriaMaestroSeguridad(
            Constantes.MODULO_SEG_USUARIOS, 
            Constantes.ACCION_SEG_CONFIGURACION, 
            "Asociación de Sistemas a usuario: " + usuario.getNombreUsuario(), 
            "", 
            valorNuevo, 
            valorAnterior
        );

        return resultado;
    }

    public SistemaUsuarioEntity mapDtoToEntity(EmpresaporSistemaDTO dto, SistemaEntity sistema) {
    SistemaUsuarioEntity entity = new SistemaUsuarioEntity();
    
    entity.setEsEliminado(dto.getEsEliminado());
    entity.setSistema(sistema);

    return entity;
}



    public List<ListarUsuariosSistemaDTO> obtenerUsuariosSistema(UsuariosporSistemaRequestDTO request) {
        return jpaSistemaUsuarioRepository.obtenerUsuariosSistema(request.getEpsId(),request.getSistemaId());

    }

     public List<ListarUsuariosSistemaDTO> obtenerSistemaPorEps(Integer epsId, Integer sistemaId,Integer usuarioOrigen) {
        return jpaSistemaUsuarioRepository.obtenerSistemaPorEps( epsId,          
                 sistemaId, 
                 usuarioOrigen);
    }

}
