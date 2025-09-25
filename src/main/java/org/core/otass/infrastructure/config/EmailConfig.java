package org.core.otass.infrastructure.config;

import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.ITemplateResolver;
import org.thymeleaf.templateresolver.StringTemplateResolver;

@Configuration
public class EmailConfig {

    @Bean(name = "stringTemplateEngine")
    public TemplateEngine stringTemplateEngine() {
        TemplateEngine engine = new TemplateEngine();
        engine.setTemplateResolver(stringTemplateResolver());
        return engine;
    }

    private ITemplateResolver stringTemplateResolver() {
        StringTemplateResolver resolver = new StringTemplateResolver();
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCacheable(false);
        resolver.setCheckExistence(false);
        resolver.setResolvablePatterns(Set.of("*")); // <--- 🔥 Esto habilita cualquier contenido como plantilla válida
        return resolver;
    }
    
}
