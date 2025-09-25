package org.core.otass.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "HistorialEnvioCorreo")
@Data
public class HistorialEnvioCorreo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nLogCorreoId")
    private Long logCorreoId;

    @Column(name = "nEpsId")
    private Integer epsId;

    @Column(name = "cCodigoPlantilla")
    private String codigoPlantilla;

    @Column(name = "cDestinatarios")
    private String destinatarios;

    @Column(name = "cAsunto")
    private String asunto;

    @Column(name = "cVariablesJson")
    private String variablesJson;

    @Column(name = "cEstatus")
    private String estatus;

    @Column(name = "cDetalleError")
    private String detalleError;

    @Column(name = "dFechaEnvio", updatable = false, insertable = false)
    private LocalDateTime fechaEnvio; 
    
}
