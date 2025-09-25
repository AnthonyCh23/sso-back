package org.core.otass.infrastructure.controller;


import java.time.LocalDateTime;
import java.util.List;

import org.core.otass.application.dto.ApiResponseDTO;
import org.core.otass.application.dto.AsociarEmpresaUsuRequestDTO;
import org.core.otass.application.dto.ListarSistemaRequestDTO;
import org.core.otass.application.dto.ListarUsuariosSistemaDTO;
import org.core.otass.application.dto.SistemaUsuarioListadoDTO;

import org.core.otass.application.dto.UsuariosporSistemaRequestDTO;
import org.core.otass.application.service.SistemasUsuarioService;

import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/sistemas-usuario")
@RequiredArgsConstructor
@Tag(name = "Sistemas por usuario", description = "Operaciones de sistemas por usuario")


public class SistemasUsuarioController {

     private final SistemasUsuarioService service;

    @PostMapping("/listar")
    @Operation(summary = "Listar sistemas asociados al usuario")
    public ResponseEntity<?> listar(@Valid @RequestBody ListarSistemaRequestDTO request) {
        return ResponseEntity.ok(service.listarSistemaporUsuario(request.getEpsId(), request.getUsuarioId()));
    }

    @PostMapping("/obtenerSistemas")
    @Operation(summary = "Obtener todas los sistemas", description = "Retorna la lista de todas los sistemas registradas y seleccionadas")
    public ResponseEntity<?> obtenerSistemas(@Valid @RequestBody ListarSistemaRequestDTO request) {
           List<SistemaUsuarioListadoDTO> epsList = service.obtenerSistemas(request.getEpsId(), request.getUsuarioId());
           return ResponseEntity.ok(epsList);
    }


    @PostMapping("/Asociacion-empresa")
    @Operation(summary = "Asociación de empresas por sistema" , description = "Asocia cada sistema a una empresa")
     public ResponseEntity<?> asociarEmpresa(@RequestBody  AsociarEmpresaUsuRequestDTO request) {
         return ResponseEntity.ok(service.asocEmpresaUsuario(request));
    }



    
    @PostMapping("/Obtener-Usuarios-Sistema")
    @Operation(summary = "Lista los usuarios por sistema" , description = "Lista los usuarios por sistemas asociados a una empresa")
     public ResponseEntity<?> obtenerUsuariosSistema(@RequestBody  UsuariosporSistemaRequestDTO request) {
        
         List<ListarUsuariosSistemaDTO> lstSistemas = service.obtenerSistemaPorEps( request.getEpsId(),request.getSistemaId(),request.getUsuarioOrigen());
         List<ListarUsuariosSistemaDTO> lstSistemasxUsuario = service.obtenerUsuariosSistema( request); 

        if (lstSistemas != null   && !lstSistemas.isEmpty()) {
                              
               if(lstSistemasxUsuario != null   && !lstSistemasxUsuario.isEmpty()){
               var response = new ApiResponseDTO<>(LocalDateTime.now(), 200, "OK", lstSistemasxUsuario);
               return ResponseEntity.ok(response);
               }
               else {
                var response = new ApiResponseDTO<>(LocalDateTime.now(), 204, "No hay usuarios disponibles", null);
               return ResponseEntity.ok(response);
               }

                
         } else {              
                var response = new ApiResponseDTO<>(LocalDateTime.now(), 205, "Falta asociar la empresa al usuario", null);
                return ResponseEntity.ok(response);

               }
         }
          


    }




