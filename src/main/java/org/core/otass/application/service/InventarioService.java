package org.core.otass.application.service;

import java.util.List;

import org.core.otass.application.dto.inventario.InventarioDTO;
import org.core.otass.application.dto.inventario.MaterialStockDTO;
import org.core.otass.application.dto.inventario.MaterialesDto;
import org.core.otass.domain.exception.MaterialException;
import org.core.otass.domain.exception.MovimientoAlmacenException;
import org.core.otass.infrastructure.config.security.JwtAuthenticatedUser;
import org.core.otass.infrastructure.persistence.repository.JpaMaterialRepository;
import org.core.otass.infrastructure.persistence.repository.JpaStockRepository;
import org.core.otass.infrastructure.persistence.repository.JpaUsuarioRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventarioService {

    private final JpaStockRepository jpaStockRepository;
    private final JpaUsuarioRepository jpaUsuarioRepository;
    private final JpaMaterialRepository jpaMaterialRepository;

    public Page<InventarioDTO> obtenerInventario(Integer epsId, Integer almacenId, Integer pagina, Integer tamanioPagina) {
        Pageable pageable = PageRequest.of(
            pagina != null ? pagina - 1 : 0,
            tamanioPagina != null ? tamanioPagina : 10
        );
        return jpaStockRepository.listarInventario(epsId, almacenId, pageable);
    }
    
    public List<MaterialesDto> obtenerMaterialesPorAlmacen(Integer almacenId) {
        return jpaStockRepository.findByAlmacen_Id(almacenId).stream()
                .map(stock -> new MaterialesDto(
                        stock.getMaterial().getCodigo(),
                        stock.getMaterial().getNombre(),
                        stock.getMaterial().getUnidadMedida() != null ? stock.getMaterial().getUnidadMedida().getNombre() : null,
                        stock.getMaterial().getStockMinimo()
                ))
                .toList();
    }

    public List<MaterialStockDTO> obtenerStockPorCodigoMaterial(String codigoMaterial) {
        Integer usuarioId = JwtAuthenticatedUser.getIdUsuario();
        Integer epsId = jpaUsuarioRepository.obtenerEpsIdPorUsuarioId(usuarioId).
            orElseThrow(() -> new MovimientoAlmacenException("Eps no encontrada"));

        // Validar que exista el código en la misma EPS
        if (!jpaMaterialRepository.existsByCodigoAndEpsId(codigoMaterial, epsId)) {
            throw new MaterialException("No existe un material con código: " + codigoMaterial);
        }
        return jpaStockRepository.listarStockPorCodigoMaterial(epsId, codigoMaterial);
    }

}
