package com.defersoft.gestion.application.service;

import com.defersoft.gestion.domain.model.DocumentStatus;
import com.defersoft.gestion.domain.model.PackageStatus;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.DocumentEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.PackageEntity;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.DocumentJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.repository.PackageJpaRepository;
import com.defersoft.gestion.infrastructure.adapter.out.storage.MinioStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class PackageService {
    
    private final PackageJpaRepository packageRepository;
    private final DocumentJpaRepository documentRepository;
    private final MinioStorageService storageService;
    
    @Transactional
    public PackageEntity generatePackage(Long clientId, Long generatedBy) {
        List<DocumentEntity> documents = documentRepository
                .findAllByClientIdAndStatusAndDeletedAtIsNull(clientId, DocumentStatus.APPROVED);
        
        if (documents.isEmpty()) {
            throw new RuntimeException("No approved documents found for client");
        }
        
        PackageEntity packageEntity = PackageEntity.builder()
                .clientId(clientId)
                .generatedBy(generatedBy)
                .packageName("package_client_" + clientId + "_" + System.currentTimeMillis() + ".zip")
                .status(PackageStatus.GENERATING)
                .includesExecutivePdf(true)
                .documentCount(documents.size())
                .generatedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();
        
        packageEntity = packageRepository.save(packageEntity);
        
        try {
            String packageKey = createZipPackage(clientId, documents, packageEntity.getPackageName());
            long fileSize = storageService.getFileSize(storageService.getPackagesBucket(), packageKey);
            
            packageEntity.setFilePath(packageKey);
            packageEntity.setFileSize(fileSize);
            packageEntity.setStatus(PackageStatus.READY);
            packageEntity = packageRepository.save(packageEntity);
            
            log.info("Package generated successfully for client {} (key: {})", clientId, packageKey);
        } catch (Exception e) {
            packageEntity.setStatus(PackageStatus.FAILED);
            packageEntity.setErrorMessage(e.getMessage());
            packageRepository.save(packageEntity);
            log.error("Failed to generate package for client {}", clientId, e);
            throw new RuntimeException("Failed to generate package", e);
        }
        
        return packageEntity;
    }
    
    private String createZipPackage(Long clientId, List<DocumentEntity> documents, String packageName) throws IOException {
        // Crear ZIP en memoria
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        try (ZipOutputStream zos = new ZipOutputStream(baos)) {
            for (DocumentEntity doc : documents) {
                // Descargar documento desde MinIO
                try (InputStream docStream = storageService.downloadFile(
                        storageService.getDocumentsBucket(), doc.getFilePath())) {
                    
                    ZipEntry entry = new ZipEntry(doc.getFileName());
                    zos.putNextEntry(entry);
                    
                    byte[] buffer = new byte[1024];
                    int length;
                    while ((length = docStream.read(buffer)) > 0) {
                        zos.write(buffer, 0, length);
                    }
                    
                    zos.closeEntry();
                } catch (Exception e) {
                    log.warn("Failed to add document {} to package", doc.getFileName(), e);
                }
            }
        }
        
        // Subir ZIP a MinIO
        byte[] zipBytes = baos.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(zipBytes);
        String packageKey = storageService.storePackage(bais, clientId, packageName);
        
        log.info("ZIP package created with {} documents, size: {} bytes", documents.size(), zipBytes.length);
        
        return packageKey;
    }
    
    @Transactional(readOnly = true)
    public List<PackageEntity> getPackagesByClient(Long clientId) {
        return packageRepository.findAllByClientIdAndDeletedAtIsNull(clientId);
    }
}
