package com.example.demo.Service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Servicio para almacenamiento de archivos en Cloudinary
 * Se activa cuando app.cloudinary.enabled=true
 */
@Service
@ConditionalOnProperty(name = "app.cloudinary.enabled", havingValue = "true")
public class CloudinaryStorageService {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryStorageService.class);

    private final Cloudinary cloudinary;

    @Value("${app.upload.max-file-size-kb:5120}")
    private long maxFileSizeKb;

    @Value("${app.upload.allowed-types:image/jpeg,image/png,image/webp}")
    private String allowedTypesConfig;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".webp");
    private static final List<String> BLOCKED_EXTENSIONS = Arrays.asList(
        ".exe", ".bat", ".cmd", ".com", ".pif", ".scr",
        ".vbs", ".js", ".jar", ".zip", ".php", ".asp", ".jsp"
    );

    @Autowired
    public CloudinaryStorageService(
            @Value("${app.cloudinary.cloud-name}") String cloudName,
            @Value("${app.cloudinary.api-key}") String apiKey,
            @Value("${app.cloudinary.api-secret}") String apiSecret) {

        if (cloudName == null || cloudName.isEmpty() ||
            apiKey == null || apiKey.isEmpty() ||
            apiSecret == null || apiSecret.isEmpty()) {
            logger.error("Credenciales de Cloudinary incompletas. Verifica las variables de entorno.");
            throw new IllegalArgumentException("Cloudinary credentials are not properly configured");
        }

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
            "cloud_name", cloudName,
            "api_key", apiKey,
            "api_secret", apiSecret
        ));
        logger.info("Cloudinary configurado exitosamente para: {}", cloudName);
    }

    /**
     * Guarda un archivo en Cloudinary
     *
     * @param file Archivo a guardar
     * @return URL pública del archivo guardado en Cloudinary
     * @throws IllegalArgumentException si el archivo no es válido
     * @throws IOException si hay error al guardar
     */
    public String saveFile(MultipartFile file) throws IOException {
        logger.info("Iniciando carga a Cloudinary: {}", file.getOriginalFilename());

        // 1. VALIDACIÓN BÁSICA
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
        validateAndGetExtension(originalFilename);

        try {
            // 5. SUBIR ARCHIVO A CLOUDINARY
            // Usar nombre original sin UUID para mejor legibilidad (Cloudinary crea versiones automáticamente)
            String publicId = "ebisu/" + System.currentTimeMillis() + "_" +
                    originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");

            Map uploadResult = cloudinary.uploader().upload(
                file.getInputStream(),
                ObjectUtils.asMap(
                    "public_id", publicId,
                    "resource_type", "auto",
                    "folder", "ebisu_uploads",
                    "overwrite", false,
                    "quality", "auto",
                    "fetch_format", "auto"
                )
            );

            String imageUrl = (String) uploadResult.get("secure_url");
            logger.info("Archivo cargado a Cloudinary exitosamente: {} -> {}", originalFilename, imageUrl);

            return imageUrl;

        } catch (IOException e) {
            logger.error("Error al cargar archivo a Cloudinary: ", e);
            throw new IOException("Error al guardar el archivo en Cloudinary. Por favor intenta de nuevo.", e);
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
     * Elimina un archivo de Cloudinary
     *
     * @param imageUrl URL del archivo guardado en Cloudinary
     * @return true si se elimina exitosamente
     */
    public boolean deleteFile(String imageUrl) {
        try {
            // Extraer public_id de la URL
            // Formato típico: https://res.cloudinary.com/<cloud_name>/image/upload/v<version>/<public_id>.<ext>
            String publicId = extractPublicIdFromUrl(imageUrl);

            if (publicId != null && !publicId.isEmpty()) {
                Map deleteResult = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
                String result = (String) deleteResult.get("result");

                if ("ok".equals(result)) {
                    logger.info("Archivo eliminado de Cloudinary: {}", publicId);
                    return true;
                }
            }
        } catch (Exception e) {
            logger.error("Error al eliminar archivo de Cloudinary: ", e);
        }

        return false;
    }

    /**
     * Extrae el public_id de una URL de Cloudinary
     */
    private String extractPublicIdFromUrl(String imageUrl) {
        try {
            // Ejemplo URL: https://res.cloudinary.com/cloud_name/image/upload/v1234567890/ebisu_uploads/1234567890_file.jpg
            if (imageUrl != null && imageUrl.contains("/upload/")) {
                String[] parts = imageUrl.split("/upload/");
                if (parts.length > 1) {
                    // Tomar la última parte y remover versión y extension
                    String lastPart = parts[1];
                    if (lastPart.contains("/")) {
                        String[] segments = lastPart.split("/", 2);
                        if (segments.length > 1) {
                            String pathWithoutExt = segments[1];
                            if (pathWithoutExt.contains(".")) {
                                return pathWithoutExt.substring(0, pathWithoutExt.lastIndexOf("."));
                            }
                            return pathWithoutExt;
                        }
                    }
                }
            }
        } catch (Exception e) {
            logger.warn("Error extrayendo public_id de URL: {}", imageUrl, e);
        }
        return null;
    }
}
