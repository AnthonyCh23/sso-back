package org.core.otass.infrastructure.persistence.specification;

import org.core.otass.infrastructure.persistence.entity.MaterialEntity;
import org.springframework.data.jpa.domain.Specification;

public class MaterialSpecification {

    private MaterialSpecification() {
        // Evita instanciación
    }

    public static Specification<MaterialEntity> codigoLike(String codigo) {
        return (root, query, cb) -> codigo == null || codigo.isBlank()
            ? cb.conjunction()
            : cb.like(cb.lower(root.get("codigo")), "%" + codigo.toLowerCase() + "%");
    }

    public static Specification<MaterialEntity> nombreLike(String nombre) {
        return (root, query, cb) -> nombre == null || nombre.isBlank()
            ? cb.conjunction()
            : cb.like(cb.lower(root.get("nombre")), "%" + nombre.toLowerCase() + "%");
    }

    public static Specification<MaterialEntity> epsIdEqual(Integer epsId) {
        return (root, query, cb) -> epsId == null
            ? cb.conjunction()
            : cb.equal(root.get("eps").get("id"), epsId);
    }

    public static Specification<MaterialEntity> familiaEqual(String familia) {
        return (root, query, cb) -> familia == null || familia.isBlank()
            ? cb.conjunction()
            : cb.equal(cb.lower(root.get("familia")), familia.toLowerCase());
    }

    public static Specification<MaterialEntity> tipoMaterialEqual(String tipoMaterial) {
        return (root, query, cb) -> tipoMaterial == null || tipoMaterial.isBlank()
            ? cb.conjunction()
            : cb.equal(cb.lower(root.get("tipoMaterial")), tipoMaterial.toLowerCase());
    }

    public static Specification<MaterialEntity> esActivoTrue() {
        return (root, query, cb) -> cb.isTrue(root.get("esActivo"));
    }

    public static Specification<MaterialEntity> esActivoFalse() {
        return (root, query, cb) -> cb.isFalse(root.get("esActivo"));
    }

    /**
     * Filtro combinado
     */
    public static Specification<MaterialEntity> filtrar(
            Integer epsId, String codigo, String familia, String nombre,
            String tipoMaterial, Boolean activo) {

        Specification<MaterialEntity> spec = Specification
            .where(epsIdEqual(epsId))
            .and(codigoLike(codigo))
            .and(familiaEqual(familia))
            .and(nombreLike(nombre))
            .and(tipoMaterialEqual(tipoMaterial));

        if (Boolean.TRUE.equals(activo)) {
            spec = spec.and(esActivoTrue());
        } else if (Boolean.FALSE.equals(activo)) {
            spec = spec.and(esActivoFalse());
        }

        return spec;
    }
}
