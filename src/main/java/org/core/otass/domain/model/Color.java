package org.core.otass.domain.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Color {
    private Integer colorId;
    private String nombre;
    private String rgb;
    private Integer epsId;
}
