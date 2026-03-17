package com.example.demo.Configuration;

import com.example.demo.Service.FileStorageService;
import com.example.demo.Service.CloudinaryStorageService;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Implementación de StorageService que puede usar local o Cloudinary
 */
public class StorageServiceImpl implements StorageService {

    private final Object storageHandler;
    private final String type;

    public StorageServiceImpl(Object storageHandler, String type) {
        this.storageHandler = storageHandler;
        this.type = type;
    }

    @Override
    public String saveFile(MultipartFile file) throws IOException {
        if ("cloudinary".equals(type)) {
            return ((CloudinaryStorageService) storageHandler).saveFile(file);
        } else {
            return ((FileStorageService) storageHandler).saveFile(file);
        }
    }

    @Override
    public boolean deleteFile(String fileIdentifier) {
        if ("cloudinary".equals(type)) {
            return ((CloudinaryStorageService) storageHandler).deleteFile(fileIdentifier);
        } else {
            return ((FileStorageService) storageHandler).deleteFile(fileIdentifier);
        }
    }

    @Override
    public String getStorageType() {
        return type;
    }
}
