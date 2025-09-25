package org.core.otass.infrastructure.persistence.specification;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.core.otass.application.dto.OrdenTrabajoFiltroDTO;
import org.core.otass.application.util.Constantes;
import org.core.otass.infrastructure.persistence.entity.OrdenTrabajoEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;

public class OrdenTrabajoSpecification {

    private OrdenTrabajoSpecification() {
        // Evita la instanciación
    }

    public static Specification<OrdenTrabajoEntity> filtrar(OrdenTrabajoFiltroDTO filtro) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            agregarSiNoNulo(filtro.epsId(), predicates, () -> cb.equal(root.get("eps").get("id"), filtro.epsId()));
            agregarSiNoNulo(filtro.esIncidente(), predicates, () -> cb.equal(root.get("esIncidente"), filtro.esIncidente()));
            agregarSiNoNulo(filtro.tipoOrden(), predicates, () -> cb.equal(root.get("tipoOrden").get("id"), filtro.tipoOrden()));
            agregarSiNoNulo(filtro.estadoOrden(), predicates, () -> cb.equal(root.get(Constantes.LABEL_ESTADO_ORDEN_TRABAJO).get("id"), filtro.estadoOrden()));
            agregarSiNoNulo(filtro.departamento(), predicates, () -> cb.equal(root.get("departamento").get("id"), filtro.departamento()));
            agregarSiNoNulo(filtro.provincia(), predicates, () -> cb.equal(root.get("provincia").get("id"), filtro.provincia()));
            agregarSiNoNulo(filtro.distrito(), predicates, () -> cb.equal(root.get("distrito").get("id"), filtro.distrito()));
            agregarSiNoNulo(filtro.circuito(), predicates, () -> cb.equal(root.get("circuito").get("id"), filtro.circuito()));
            agregarSiNoNulo(filtro.fechaInicio(), predicates, () -> cb.greaterThanOrEqualTo(root.get("fechaCreacion"), filtro.fechaInicio().atStartOfDay()));
            agregarSiNoNulo(filtro.fechaFinalizacion(), predicates, () -> cb.lessThanOrEqualTo(root.get("fechaCreacion"), filtro.fechaFinalizacion().atTime(LocalTime.MAX)));
            agregarSiNoNulo(filtro.prioridad(), predicates, () -> cb.equal(root.get("prioridad").get("id"), filtro.prioridad()));
            agregarSiNoNulo(filtro.numeroOrden(), predicates, () -> cb.equal(root.get("numeroOrden"), filtro.numeroOrden()));

            predicates.add(cb.isTrue(root.get(Constantes.LABEL_ESTADO_ORDEN_TRABAJO).get("esHabilitaReasignacion")));
            predicates.add(cb.isFalse(root.get("esEliminado"))); // siempre

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<OrdenTrabajoEntity> existePorNumeroConexionYEstadoDistinto(Integer epsId, String numeroConexion, List<Integer> idsExcluidos) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (epsId != null) {
                predicates.add(cb.equal(root.get("eps").get("id"), epsId));
            }

            if (numeroConexion != null && !numeroConexion.isBlank()) {
                predicates.add(cb.equal(root.get("numeroConexion"), numeroConexion));
            }

            if (idsExcluidos != null && !idsExcluidos.isEmpty()) {
                predicates.add(cb.not(root.get(Constantes.LABEL_ESTADO_ORDEN_TRABAJO).get("id").in(idsExcluidos)));
            }

            predicates.add(cb.isFalse(root.get("esEliminado"))); // siempre

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }


    @FunctionalInterface
    private interface PredicateSupplier {
        Predicate get();
    }

    private static <T> void agregarSiNoNulo(T valor, List<Predicate> predicates, PredicateSupplier supplier) {
        if (valor != null) {
            predicates.add(supplier.get());
        }
    }

}
