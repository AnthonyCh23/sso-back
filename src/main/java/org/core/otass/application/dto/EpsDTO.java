package org.core.otass.application.dto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class EpsDTO {
    private Integer id;
    private String nombre;
    private String codigo;
    private String sigla;
    private String logo;
    private String logoMini;
    private String imagen;
    private Boolean esEliminado;
    private String representante;
    private String direccionFiscal;
    private String direccionComercial;
    private String telefono;
    private String website;
    private String email;
    private String paleta;
}
