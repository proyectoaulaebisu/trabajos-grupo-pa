package com.example.demo.Service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Service
public class FileStorageService {

    // Carpeta relativa al proyecto
    private final String uploadDir = "uploads";

    public String saveFile(MultipartFile file) throws IOException {
        // Crear directorios si no existen
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generar nombre único para el archivo
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        // Ruta completa del archivo
        Path filePath = uploadPath.resolve(fileName);

        // Guardar archivo, sobrescribiendo si ya existe
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // Retornar la ruta relativa para almacenar en la base de datos
        return "/uploads/" + fileName;
    }
}
