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

@Getter
@Setter
@NoArgsConstructor 
@AllArgsConstructor
@Entity
@Table(name = "Turno")
public class TurnoEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "nTurnoId")
    private Integer nTurnoId;

    @Column(name = "nEpsId")
    private Integer epsId;

    @Column(name = "cNombre")
    private String cNombre;

    @Column(name = "cCodigo")
    private String cCodigo;

    @Column(name = "bEsEliminado")
    private Boolean bEsEliminado;

    @Column(name = "dHoraInicio")
    private String dHoraInicio;
    
    @Column(name = "dHoraFin")
    private String dHoraFin; 
    
    @Column(name = "dFechaCreacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "dFechaModificacion")
    private LocalDateTime fechaModificacion;
    
    public Integer getNTurnoId() {
        return nTurnoId;
    }

    public void setNTurnoId(Integer nTurnoId) {
        this.nTurnoId = nTurnoId;
    }

    public String getCNombret() {
        return cNombre;
    }

    public void setCNombret(String cNombre) {
        this.cNombre = cNombre;
    }

    public String getCCodigo() {
        return cCodigo;
    }

    public void setCCodigo(String cCodigo) {
        this.cCodigo = cCodigo;
    }
    
    public TurnoEntity(Integer id) {
        this.nTurnoId = id;
    }

    public Boolean getbEsEliminado() {
        return bEsEliminado;
    }

    public void setbEsEliminado(Boolean bEsEliminado) {
        this.bEsEliminado = bEsEliminado;
    }

    public Integer getEpsId() {
        return epsId;
    }

    public void setEpsId(Integer epsId) {
        this.epsId = epsId;
    }

    public String getdHoraInicio() {
        return dHoraInicio;
    }

    public void setdHoraInicio(String dHoraInicio) {
        this.dHoraInicio = dHoraInicio;
    }

    public String getdHoraFin() {
        return dHoraFin;
    }

    public void setdHoraFin(String dHoraFin) {
        this.dHoraFin = dHoraFin;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaModificacion() {
        return fechaModificacion;
    }

    public void setFechaModificacion(LocalDateTime fechaModificacion) {
        this.fechaModificacion = fechaModificacion;
    }

    
    
}
