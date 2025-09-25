package org.core.otass.infrastructure.persistence.specification;

import org.core.otass.infrastructure.persistence.entity.PersonalEntity;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public class PersonalSpecification {

    private PersonalSpecification() {
        // Evita la instanciación
    }

    public static Specification<PersonalEntity> filtrar(
            Integer epsId,
            Integer cargoId,
            Integer ntipoDocumentoId,
            String numeroDocumento,
            String apellido,
            Boolean esEliminado,
            String apellidoPaterno,
            String primerNombre
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            addIfNotNull(epsId, p -> predicates.add(cb.equal(root.get("eps").get("id"), p)));
            addIfNotNull(cargoId, p -> predicates.add(cb.equal(root.get("cargo").get("id"), p)));
            addIfNotBlank(numeroDocumento, p -> predicates.add(cb.like(root.get("numeroDocumento"), "%" + p + "%")));
            addIfNotNull(ntipoDocumentoId, p -> predicates.add(cb.equal(root.get("tipoDocumento").get("id"), p)));
            addIfNotBlank(apellido, p -> predicates.add(
                    cb.or(
                            cb.like(root.get("apellidoPaterno"), "%" + p + "%"),
                            cb.like(root.get("apellidoMaterno"), "%" + p + "%")
                    )
            ));
            addIfNotNull(esEliminado, p -> predicates.add(cb.equal(root.get("esEliminado"), p)));
            addIfNotBlank(apellidoPaterno, p -> predicates.add(cb.like(root.get("apellidoPaterno"), "%" + p + "%")));
            addIfNotBlank(primerNombre, p -> predicates.add(cb.like(root.get("primerNombre"), "%" + p + "%")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static <T> void addIfNotNull(T value, java.util.function.Consumer<T> consumer) {
        if (value != null) {
            consumer.accept(value);
        }
    }

    private static void addIfNotBlank(String value, java.util.function.Consumer<String> consumer) {
        if (value != null && !value.isBlank()) {
            consumer.accept(value);
        }
    }
}
