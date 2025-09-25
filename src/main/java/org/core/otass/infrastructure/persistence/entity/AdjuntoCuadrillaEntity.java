package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "AdjuntoCuadrilla")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AdjuntoCuadrillaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAdjuntoCuadrillaId")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "nCuadrillaId", referencedColumnName = "nCuadrillaId")
    private CuadrillaOrdenEntity cuadrilla;

    @Column(name = "cFormato", length = 4)
    private String formato;

    @Column(name = "cArchivo", length = 25)
    private String nombreArchivo;

    @Column(name = "dFechaCreacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
}
