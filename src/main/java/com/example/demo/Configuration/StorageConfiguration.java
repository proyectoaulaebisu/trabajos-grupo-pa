package com.example.demo.Configuration;

import com.example.demo.Service.FileStorageService;
import com.example.demo.Service.CloudinaryStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Configuración para seleccionar dinámicamente entre almacenamiento local o Cloudinary
 */
@Configuration
public class StorageConfiguration {

    private static final Logger logger = LoggerFactory.getLogger(StorageConfiguration.class);

    @Value("${app.storage.type:local}")
    private String storageType;

    /**
     * Bean que actúa como interfaz común para ambos tipos de almacenamiento
     * Retorna FileStorageService para local, o delega a Cloudinary
     */
    @Bean
    @Primary
    public StorageService storageService(
            @Autowired(required = false) FileStorageService fileStorageService,
            @Autowired(required = false) CloudinaryStorageService cloudinaryStorageService) {

        logger.info("Configurando almacenamiento: {}", storageType);

        if ("cloudinary".equalsIgnoreCase(storageType)) {
            if (cloudinaryStorageService != null) {
                logger.info("✓ Almacenamiento Cloudinary activado");
                return new StorageServiceImpl(cloudinaryStorageService, "cloudinary");
            } else {
                logger.warn("Cloudinary solicitado pero no está disponible. Fallback a almacenamiento local.");
                return new StorageServiceImpl(fileStorageService, "local");
            }
        }

        logger.info("✓ Almacenamiento local activado");
        return new StorageServiceImpl(fileStorageService, "local");
    }
}
