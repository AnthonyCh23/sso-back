package org.core.otass.application.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ColorDTO {
    private Integer colorId;
    private String nombre;
    private String rgb;
    private String codigo;
    private Integer epsId;
}
