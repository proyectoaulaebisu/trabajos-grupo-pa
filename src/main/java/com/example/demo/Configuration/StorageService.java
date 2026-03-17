package com.example.demo.Configuration;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Interfaz común para servicios de almacenamiento
 */
public interface StorageService {
    /**
     * Guarda un archivo
     * @param file Archivo a guardar
     * @return URL o ruta del archivo guardado
     * @throws IOException en caso de error
     */
    String saveFile(MultipartFile file) throws IOException;

    /**
     * Elimina un archivo
     * @param fileIdentifier Identificador del archivo (ruta o URL)
     * @return true si se elimina exitosamente
     */
    boolean deleteFile(String fileIdentifier);

    /**
     * Obtiene el tipo de almacenamiento
     * @return "local" o "cloudinary"
     */
    String getStorageType();
}
