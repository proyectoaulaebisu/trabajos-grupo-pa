package com.example.demo.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    // Carpeta de uploads configurable desde application.properties
    @Value("${app.upload.dir:${user.home}/ebisu/uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // Resolver la ruta absoluta de la carpeta uploads
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();

        // Mapeo para servir archivos desde /uploads/** hacia la carpeta uploads
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath + "/");

        // Mapeo adicional para compatibilidad con URLs antiguas
        registry.addResourceHandler("/img/ImgProductos/**")
                .addResourceLocations("file:" + uploadPath + "/")
                .addResourceLocations("classpath:/static/img/ImgProductos/");

        // También mantener los recursos estáticos normales (img, css, js)
        registry.addResourceHandler("/img/**")
                .addResourceLocations("classpath:/static/img/");
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/");
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/");
    }
}
