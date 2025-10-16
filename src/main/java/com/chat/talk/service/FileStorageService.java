package com.chat.talk.service;

import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import io.jsonwebtoken.io.IOException;

@Service
public class FileStorageService {

    @Value("${upload.path}")
    private String uploadPath;

    public String storeFile(MultipartFile file) throws IOException {
        try {
            // Sanitize filename
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
            
            // Generate unique filename
            String fileName = UUID.randomUUID().toString() + "_" + 
                            originalFileName;
            
            // Create directory if not exists
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // Save file
            Path targetLocation = uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (java.io.IOException e) {
            throw new IOException("Failed to store file: " + file.getOriginalFilename(), e);
        }
    }
    
    public UrlResource loadFileAsResource(String fileName) throws IOException {
        try {
            Path filePath = Paths.get(uploadPath).resolve(fileName);
            UrlResource resource = new UrlResource(filePath.toUri());
        
        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new FileNotFoundException("File not found: " + fileName);
        }
        } catch (Exception e) {
            throw new IOException("Failed to store file: ", e);
        }
    }
    
    public void deleteFile(String fileName) throws IOException {
        try {
            Path filePath = Paths.get(uploadPath).resolve(fileName);
        Files.deleteIfExists(filePath);
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
}
