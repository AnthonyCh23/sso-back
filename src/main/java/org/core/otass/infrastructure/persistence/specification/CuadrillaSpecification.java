package org.core.otass.infrastructure.persistence.specification;

import org.core.otass.infrastructure.persistence.entity.CuadrillaOrdenEntity;
import org.springframework.data.jpa.domain.Specification;

public class CuadrillaSpecification {

    private CuadrillaSpecification(){
        // Evita la instanciación
    }

    public static Specification<CuadrillaOrdenEntity> conTurnoId(Integer turnoId) {
        return (root, query, cb) -> turnoId == null ? null : cb.equal(root.get("nTurnoId"), turnoId);
    }

    public static Specification<CuadrillaOrdenEntity> conEncargadoId(Integer encargadoId) {
        return (root, query, cb) -> encargadoId == null ? null : cb.equal(root.get("nPersonalId"), encargadoId);
    }

    public static Specification<CuadrillaOrdenEntity> conTipoCuadrillaId(Integer tipoCuadrillaId) {
        return (root, query, cb) -> tipoCuadrillaId == null ? null : cb.equal(root.get("nMaestroTipoId"), tipoCuadrillaId);
    }

    public static Specification<CuadrillaOrdenEntity> conEpsId(Integer epsId) {
        return (root, query, cb) -> epsId == null ? null : cb.equal(root.get("epsId"), epsId);
    }

    public static Specification<CuadrillaOrdenEntity> noEliminados() {
        return (root, query, cb) -> cb.isFalse(root.get("esEliminado"));
    }
}

