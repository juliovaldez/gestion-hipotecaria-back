package com.defersoft.gestion.infrastructure.adapter.out.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Servicio de almacenamiento local de archivos.
 * Implementación open-source alternativa a S3/GCS.
 */
@Slf4j
@Service
public class LocalStorageService {
    
    private final Path rootLocation;
    
    public LocalStorageService(@Value("${application.storage.base-path}") String basePath) {
        this.rootLocation = Paths.get(basePath);
        init();
    }
    
    /**
     * Inicializa el directorio de almacenamiento
     */
    public void init() {
        try {
            if (!Files.exists(rootLocation)) {
                Files.createDirectories(rootLocation);
                log.info("Created storage directory: {}", rootLocation);
            }
        } catch (IOException e) {
            log.error("Could not initialize storage", e);
            throw new RuntimeException("Could not initialize storage", e);
        }
    }
    
    /**
     * Almacena un archivo
     * 
     * @param file Archivo a almacenar
     * @param subdirectory Subdirectorio (ej: "documents", "packages")
     * @return Ruta relativa del archivo almacenado
     */
    public String store(MultipartFile file, String subdirectory) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("Failed to store empty file");
            }
            
            // Crear subdirectorio si no existe
            Path subdir = rootLocation.resolve(subdirectory);
            if (!Files.exists(subdir)) {
                Files.createDirectories(subdir);
            }
            
            // Generar nombre único con fecha
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".") 
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
            
            String uniqueFilename = String.format("%s_%s%s", 
                LocalDate.now().toString(),
                UUID.randomUUID().toString(),
                extension
            );
            
            Path destinationFile = subdir.resolve(uniqueFilename).normalize().toAbsolutePath();
            
            // Validar que el archivo esté dentro del directorio permitido
            if (!destinationFile.getParent().equals(subdir.toAbsolutePath())) {
                throw new SecurityException("Cannot store file outside current directory");
            }
            
            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }
            
            String relativePath = subdirectory + "/" + uniqueFilename;
            log.info("File stored successfully: {}", relativePath);
            
            return relativePath;
            
        } catch (IOException e) {
            log.error("Failed to store file", e);
            throw new RuntimeException("Failed to store file", e);
        }
    }
    
    /**
     * Carga un archivo
     * 
     * @param relativePath Ruta relativa del archivo
     * @return Path del archivo
     */
    public Path load(String relativePath) {
        return rootLocation.resolve(relativePath).normalize();
    }
    
    /**
     * Elimina un archivo
     * 
     * @param relativePath Ruta relativa del archivo
     */
    public void delete(String relativePath) {
        try {
            Path file = load(relativePath);
            Files.deleteIfExists(file);
            log.info("File deleted: {}", relativePath);
        } catch (IOException e) {
            log.error("Failed to delete file: {}", relativePath, e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }
    
    /**
     * Verifica si un archivo existe
     * 
     * @param relativePath Ruta relativa del archivo
     * @return true si existe, false en caso contrario
     */
    public boolean exists(String relativePath) {
        Path file = load(relativePath);
        return Files.exists(file);
    }
    
    /**
     * Obtiene el tamaño de un archivo
     * 
     * @param relativePath Ruta relativa del archivo
     * @return Tamaño en bytes
     */
    public long getFileSize(String relativePath) {
        try {
            Path file = load(relativePath);
            return Files.size(file);
        } catch (IOException e) {
            log.error("Failed to get file size: {}", relativePath, e);
            return 0;
        }
    }
}
