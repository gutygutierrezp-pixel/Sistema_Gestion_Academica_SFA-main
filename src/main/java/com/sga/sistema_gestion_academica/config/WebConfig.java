package com.sga.sistema_gestion_academica.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${sga.uploads.tramites}")
    private String rutaUploads;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String absolutePath = "file:" + Paths.get(rutaUploads).toAbsolutePath().toString() + "/";
        registry.addResourceHandler("/uploads/tramites/**")
                .addResourceLocations(absolutePath);
    }
}
