package org.core.otass.infrastructure.persistence.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "Ubigeo")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UbigeoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nUbigeoId")
    private Integer id;

    @Column(name = "cCodigoUbigeo", length = 6)
    private String codigoUbigeo;

    @Column(name = "cNombre", length = 150, nullable = false)
    private String nombre;

    @Column(name = "nNivel", nullable = false)
    private Integer nivel;

    @Column(name = "nCodigoUbigeoParent", length = 4)
    private String codigoUbigeoParent;

    @Column(name = "bEsEliminado")
    private Boolean esEliminado;

    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "cCodigoUbigeoCompleto", length = 8)
    private String codigoUbigeoCompleto;
}
