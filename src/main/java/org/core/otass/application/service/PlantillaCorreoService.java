package org.core.otass.application.service;

import java.util.Map;

import org.core.otass.infrastructure.persistence.entity.PlantillaCorreoEntity;
import org.core.otass.infrastructure.persistence.repository.JpaPlantillaCorreoRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PlantillaCorreoService {

    private final JpaPlantillaCorreoRepository plantillaRepo;
    @Qualifier("stringTemplateEngine")
    private final TemplateEngine templateEngine;

    public String procesarPlantilla(String codigo, Integer epsId, Map<String, Object> variables) {
        PlantillaCorreoEntity plantilla = plantillaRepo.findByCodigoAndEps_IdAndEsEliminadoFalse(codigo, epsId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la plantilla con código: " + codigo));

        Context context = new Context();
        context.setVariables(variables);

        // Aquí la clave: primero asignas el contenido como una plantilla en el engine directamente
        TemplateEngine engine = new TemplateEngine();
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(false);
        resolver.setCheckExistence(false);
        engine.setTemplateResolver(resolver);

        return engine.process(plantilla.getCuerpoHtml(), context);
    }

    public String obtenerAsuntoPlantilla(String codigo, Integer epsId) {
        return plantillaRepo.findByCodigoAndEps_IdAndEsEliminadoFalse(codigo, epsId)
                .map(PlantillaCorreoEntity::getAsunto)
                .orElse("Sin asunto");
    }
}

