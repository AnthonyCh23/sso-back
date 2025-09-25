package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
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
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "AdjuntoCatastroActivosOrdenTrabajo")
@Schema(description = "Entidad de la tabla AdjuntoCatastroActivosOrdenTrabajo") 
public class AdjuntoCatastroActivosOrdenTrabajoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nAdjuntoCatastroActivosId")
    private Integer id;
    
    @ManyToOne
    @JoinColumn(name = "nCatastroActivosId", referencedColumnName = "nCatastroActivosId")
    private  CatastroActivoEntity catastroActivo;

    @Column(name = "cFormato")
    private String formato;

    @Column(name = "cArchivo")
    private String archivo;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "cNombreOriginalArchivo")
    private String nombreOriginalArchivo;

}
