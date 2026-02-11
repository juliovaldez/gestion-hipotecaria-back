package com.defersoft.gestion.infrastructure.adapter.out.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Servicio de almacenamiento usando MinIO (S3-compatible).
 * MinIO es una solución open-source de almacenamiento de objetos.
 * 
 * Características:
 * - Compatible con API de AWS S3
 * - Almacenamiento local sin costos cloud
 * - Versionado de objetos
 * - Encriptación
 * - Fácil migración a AWS S3 en el futuro
 */
@Service
public class MinioStorageService {

    private static final Logger log = LoggerFactory.getLogger(MinioStorageService.class);

    private final S3Client s3Client;
    private final String endpoint;
    
    @Value("${minio.bucket.documents}")
    private String documentsBucket;
    
    @Value("${minio.bucket.packages}")
    private String packagesBucket;
    
    @Value("${minio.bucket.templates}")
    private String templatesBucket;
    
    public MinioStorageService(
            @Value("${minio.endpoint}") String endpoint,
            @Value("${minio.access-key}") String accessKey,
            @Value("${minio.secret-key}") String secretKey) {
        
        AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
        
        this.endpoint = endpoint.replaceAll("/$", ""); // quitar trailing slash
        this.s3Client = S3Client.builder()
                .endpointOverride(URI.create(this.endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .region(Region.US_EAST_1) // MinIO no usa regiones, pero es requerido por el SDK
                .forcePathStyle(true) // Importante para MinIO: usa path-style en lugar de virtual-hosted-style
                .build();
        
        log.info("MinIO S3Client initialized with endpoint: {}", this.endpoint);
    }
    
    /**
     * Inicializa los buckets necesarios al arrancar la aplicación
     */
    @PostConstruct
    public void init() {
        createBucketIfNotExists(documentsBucket);
        createBucketIfNotExists(packagesBucket);
        createBucketIfNotExists(templatesBucket);
        log.info("MinIO buckets initialized: {}, {}, {}", 
                documentsBucket, packagesBucket, templatesBucket);
    }
    
    /**
     * Crea un bucket si no existe
     */
    private void createBucketIfNotExists(String bucketName) {
        try {
            HeadBucketRequest headBucketRequest = HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build();
            s3Client.headBucket(headBucketRequest);
            log.debug("Bucket already exists: {}", bucketName);
        } catch (NoSuchBucketException e) {
            try {
                CreateBucketRequest createBucketRequest = CreateBucketRequest.builder()
                        .bucket(bucketName)
                        .build();
                s3Client.createBucket(createBucketRequest);
                log.info("Bucket created successfully: {}", bucketName);
            } catch (Exception ex) {
                log.error("Failed to create bucket: {}", bucketName, ex);
                throw new RuntimeException("Failed to create bucket: " + bucketName, ex);
            }
        } catch (Exception e) {
            log.error("Error checking bucket existence: {}", bucketName, e);
        }
    }
    
    /**
     * Almacena un documento del cliente
     * 
     * @param file Archivo a almacenar
     * @param clientId ID del cliente
     * @param documentType Tipo de documento (identification, income, property, other)
     * @return Key del objeto almacenado en MinIO
     */
    public String storeDocument(MultipartFile file, Long clientId, String documentType) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("Cannot store empty file");
            }
            
            String key = generateDocumentKey(clientId, documentType, file.getOriginalFilename());
            uploadFile(documentsBucket, key, file.getInputStream(), 
                      file.getContentType(), file.getSize());
            
            log.info("Document stored successfully: bucket={}, key={}", documentsBucket, key);
            return key;
            
        } catch (IOException e) {
            log.error("Failed to store document", e);
            throw new RuntimeException("Failed to store document", e);
        }
    }
    
    /**
     * Almacena un paquete ZIP
     * 
     * @param inputStream Stream del archivo ZIP
     * @param clientId ID del cliente
     * @param packageName Nombre del paquete
     * @return Key del objeto almacenado
     */
    public String storePackage(InputStream inputStream, Long clientId, String packageName) {
        try {
            String key = generatePackageKey(clientId, packageName);
            uploadFile(packagesBucket, key, inputStream, "application/zip", -1);
            
            log.info("Package stored successfully: bucket={}, key={}", packagesBucket, key);
            return key;
            
        } catch (Exception e) {
            log.error("Failed to store package", e);
            throw new RuntimeException("Failed to store package", e);
        }
    }
    
    /**
     * Descarga un archivo desde MinIO
     * 
     * @param bucketName Nombre del bucket
     * @param key Key del objeto
     * @return InputStream del archivo
     */
    public InputStream downloadFile(String bucketName, String key) {
        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            log.debug("Downloading file: bucket={}, key={}", bucketName, key);
            return s3Client.getObject(getObjectRequest);
            
        } catch (NoSuchKeyException e) {
            log.error("File not found: bucket={}, key={}", bucketName, key);
            throw new RuntimeException("File not found: " + key, e);
        } catch (Exception e) {
            log.error("Failed to download file: bucket={}, key={}", bucketName, key, e);
            throw new RuntimeException("Failed to download file", e);
        }
    }
    
    /**
     * Elimina un archivo de MinIO
     * 
     * @param bucketName Nombre del bucket
     * @param key Key del objeto
     */
    public void deleteFile(String bucketName, String key) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            s3Client.deleteObject(deleteObjectRequest);
            log.info("File deleted successfully: bucket={}, key={}", bucketName, key);
            
        } catch (Exception e) {
            log.error("Failed to delete file: bucket={}, key={}", bucketName, key, e);
            throw new RuntimeException("Failed to delete file", e);
        }
    }
    
    /**
     * Verifica si un archivo existe
     * 
     * @param bucketName Nombre del bucket
     * @param key Key del objeto
     * @return true si existe, false en caso contrario
     */
    public boolean fileExists(String bucketName, String key) {
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            s3Client.headObject(headObjectRequest);
            return true;
            
        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            log.error("Error checking file existence: bucket={}, key={}", bucketName, key, e);
            return false;
        }
    }
    
    /**
     * Obtiene el tamaño de un archivo
     * 
     * @param bucketName Nombre del bucket
     * @param key Key del objeto
     * @return Tamaño en bytes
     */
    public long getFileSize(String bucketName, String key) {
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();
            
            HeadObjectResponse response = s3Client.headObject(headObjectRequest);
            return response.contentLength();
            
        } catch (Exception e) {
            log.error("Failed to get file size: bucket={}, key={}", bucketName, key, e);
            return 0;
        }
    }
    
    /**
     * Genera URL pública para acceso directo al archivo
     * Nota: En producción, usar URLs presignadas con expiración
     * 
     * @param bucketName Nombre del bucket
     * @param key Key del objeto
     * @return URL de acceso
     */
    public String getFileUrl(String bucketName, String key) {
        // Para desarrollo: URL directa de MinIO
        // Para producción: implementar URLs presignadas con expiración
        return String.format("%s/%s/%s", endpoint, bucketName, key);
    }
    
    /**
     * Sube un archivo a MinIO
     */
    private void uploadFile(String bucketName, String key, InputStream inputStream, 
                           String contentType, long contentLength) {
        try {
            PutObjectRequest.Builder requestBuilder = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .contentType(contentType != null ? contentType : "application/octet-stream");
            
            RequestBody requestBody;
            if (contentLength > 0) {
                requestBody = RequestBody.fromInputStream(inputStream, contentLength);
            } else {
                // Si no conocemos el tamaño, leemos todo el stream
                requestBody = RequestBody.fromInputStream(inputStream, inputStream.available());
            }
            
            s3Client.putObject(requestBuilder.build(), requestBody);
            log.debug("File uploaded successfully: bucket={}, key={}", bucketName, key);
            
        } catch (Exception e) {
            log.error("Failed to upload file to MinIO: bucket={}, key={}", bucketName, key, e);
            throw new RuntimeException("Failed to upload file", e);
        }
    }
    
    /**
     * Genera la key para un documento
     * Formato: clients/{clientId}/{documentType}/{uuid}_{timestamp}.{ext}
     */
    private String generateDocumentKey(Long clientId, String documentType, String originalFilename) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String extension = getFileExtension(originalFilename);
        String uuid = UUID.randomUUID().toString().substring(0, 8); // Solo primeros 8 caracteres
        
        return String.format("clients/%d/%s/%s_%s%s", 
                clientId, documentType, uuid, timestamp, extension);
    }
    
    /**
     * Genera la key para un paquete
     * Formato: {clientId}/{packageName}_{timestamp}.zip
     */
    private String generatePackageKey(Long clientId, String packageName) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String sanitizedName = packageName.replaceAll("[^a-zA-Z0-9-_]", "_");
        
        return String.format("%d/%s_%s.zip", clientId, sanitizedName, timestamp);
    }
    
    /**
     * Extrae la extensión del archivo
     */
    private String getFileExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf("."));
        }
        return "";
    }
    
    // Getters para los buckets
    
    public String getDocumentsBucket() {
        return documentsBucket;
    }
    
    public String getPackagesBucket() {
        return packagesBucket;
    }
    
    public String getTemplatesBucket() {
        return templatesBucket;
    }
}
