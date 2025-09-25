package org.core.otass.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins(
                            "http://localhost:4200",
                            "http://10.96.17.135:8086", // dev
                            "http://10.96.17.135:8087", // qa
                            "http://10.96.17.135:8088", // uat (antiguo)
                            "https://otassuat.sesitdigital.com", // UAT - nuevo front https
                            "http://otassuat.sesitdigital.com", // UAT - nuevo front http
                            "http://otassuatback.sesitdigital.com", // swagger http
                            "https://otassuatback.sesitdigital.com" // swagger https
                        )
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("Authorization", "Content-Type", "X-Requested-With", "Accept", "token")
                        .exposedHeaders("Authorization")
                        .allowCredentials(true);
            }
        };
    }
}
