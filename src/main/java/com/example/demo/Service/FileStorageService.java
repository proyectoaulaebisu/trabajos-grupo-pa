package com.example.demo.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileStorageService {

    @Value("${app.upload.dir:${user.home}/ebisu/uploads}")
    private String uploadDir;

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
        
        // Guardar archivo
        Files.copy(file.getInputStream(), filePath);
        
        // Retornar la ruta relativa para almacenar en la base de datos
        return "/uploads/" + fileName;
    }
}