package com.example.demo.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Servicio para gestionar la carga de archivos con validaciones de seguridad
 */
@Service
public class FileStorageService {

    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);

    @Value("${app.upload.dir:${user.home}/ebisu/uploads}")
    private String uploadDir;

    @Value("${app.upload.max-file-size-kb:5120}")
    private long maxFileSizeKb;

    @Value("${app.upload.allowed-types:image/jpeg,image/png,image/webp}")
    private String allowedTypesConfig;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".webp");
    private static final List<String> BLOCKED_EXTENSIONS = Arrays.asList(
        ".exe", ".bat", ".cmd", ".com", ".pif", ".scr",
        ".vbs", ".js", ".jar", ".zip", ".php", ".asp", ".jsp"
    );

    /**
     * Guarda un archivo con validaciones de seguridad
     * 
     * @param file Archivo a guardar
     * @return Ruta relativa del archivo guardado
     * @throws IllegalArgumentException si el archivo no es válido
     * @throws IOException si hay error al guardar
     */
    public String saveFile(MultipartFile file) throws IOException {
        logger.info("Iniciando carga de archivo: {}", file.getOriginalFilename());

        // 1. VALIDAR QUE NO SEA NULO
        if (file == null || file.isEmpty()) {
            logger.warn("Intento de carga de archivo vacío");
            throw new IllegalArgumentException("El archivo no puede estar vacío");
        }

        // 2. VALIDAR TAMAÑO
        validateFileSize(file);

        // 3. VALIDAR TIPO MIME
        validateMimeType(file);

        // 4. VALIDAR NOMBRE Y EXTENSIÓN
        String originalFilename = file.getOriginalFilename();
        String extension = validateAndGetExtension(originalFilename);

        // 5. CREAR DIRECTORIO SI NO EXISTE
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            try {
                Files.createDirectories(uploadPath);
                logger.info("Directorio de carga creado: {}", uploadPath.toAbsolutePath());
            } catch (IOException e) {
                logger.error("Error al crear directorio de uploads: ", e);
                throw e;
            }
        }

        // 6. GENERAR NOMBRE SEGURO CON UUID
        String fileName = UUID.randomUUID().toString() + extension.toLowerCase();
        Path filePath = uploadPath.resolve(fileName);

        // 7. VALIDAR CONTRA PATH TRAVERSAL ATTACK
        validatePathSecurity(uploadPath, filePath);

        // 8. GUARDAR ARCHIVO
        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            logger.info("Archivo guardado exitosamente: {} -> {}", originalFilename, fileName);
            return "/uploads/" + fileName;
        } catch (IOException e) {
            logger.error("Error al guardar archivo: ", e);
            throw new IOException("Error al guardar el archivo. Por favor intenta de nuevo.", e);
        }
    }

    /**
     * Valida el tamaño del archivo
     */
    private void validateFileSize(MultipartFile file) {
        long fileSizeInKb = file.getSize() / 1024;
        if (fileSizeInKb > maxFileSizeKb) {
            logger.warn("Archivo demasiado grande. Tamaño: {}KB, Límite: {}KB", fileSizeInKb, maxFileSizeKb);
            throw new IllegalArgumentException(
                String.format("El archivo es demasiado grande. Máximo: %dMB", maxFileSizeKb / 1024)
            );
        }
    }

    /**
     * Valida el tipo MIME del archivo
     */
    private void validateMimeType(MultipartFile file) {
        String contentType = file.getContentType();
        
        if (contentType == null || contentType.isEmpty()) {
            logger.warn("Content-Type no especificado o vacío para: {}", file.getOriginalFilename());
            throw new IllegalArgumentException("Tipo de archivo no válido");
        }

        List<String> allowedTypes = Arrays.asList(allowedTypesConfig.split(","));
        boolean isValidType = allowedTypes.stream()
            .anyMatch(type -> contentType.equalsIgnoreCase(type.trim()));

        if (!isValidType) {
            logger.warn("Content-Type no permitido: {} para archivo: {}", contentType, file.getOriginalFilename());
            throw new IllegalArgumentException(
                "Solo se permiten imágenes (JPEG, PNG, WebP)"
            );
        }
    }

    /**
     * Valida y extrae la extensión del archivo
     */
    private String validateAndGetExtension(String originalFilename) {
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("El nombre del archivo es inválido");
        }

        // Obtener extensión
        final String extension;
        if (originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        } else {
            extension = "";
        }

        // Validar que no sea una extensión bloqueada
        if (BLOCKED_EXTENSIONS.stream().anyMatch(ext -> extension.equalsIgnoreCase(ext))) {
            logger.error("ALERTA: Intento de cargar archivo con extensión bloqueada: {}", extension);
            throw new SecurityException("Tipo de archivo no permitido por razones de seguridad");
        }

        // Validar que sea una extensión permitida
        if (!ALLOWED_EXTENSIONS.stream().anyMatch(ext -> extension.equalsIgnoreCase(ext))) {
            logger.warn("Extensión no permitida: {} para archivo: {}", extension, originalFilename);
            throw new IllegalArgumentException(
                "Formato de archivo no permitido. Solo JPEG, PNG y WebP"
            );
        }

        return extension;
    }

    /**
     * Valida que el archivo no intente escapar del directorio de uploads (Path Traversal Attack)
     */
    private void validatePathSecurity(Path uploadPath, Path filePath) throws IOException {
        Path normalizedPath = filePath.normalize();
        Path normalizedUploadPath = uploadPath.normalize();

        if (!normalizedPath.startsWith(normalizedUploadPath)) {
            logger.error("ALERTA DE SEGURIDAD: Intento de Path Traversal detectado en: {}", filePath);
            throw new SecurityException("Ruta de archivo inválida. Intento de path traversal detectado.");
        }
    }

    /**
     * Elimina un archivo (operación segura)
     */
    public boolean deleteFile(String fileName) {
        try {
            Path filePath = Paths.get(uploadDir, fileName);
            
            // Validación de seguridad
            Path uploadPath = Paths.get(uploadDir);
            if (!filePath.normalize().startsWith(uploadPath.normalize())) {
                logger.error("Intento de eliminar archivo fuera del directorio permitido: {}", filePath);
                throw new SecurityException("Ruta inválida");
            }

            if (Files.exists(filePath)) {
                Files.delete(filePath);
                logger.info("Archivo eliminado: {}", fileName);
                return true;
            }
        } catch (IOException e) {
            logger.error("Error al eliminar archivo {}: ", fileName, e);
        }
        return false;
    }
}


