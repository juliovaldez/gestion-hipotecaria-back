package com.defersoft.gestion.infrastructure.adapter.in.rest;

import com.defersoft.gestion.application.service.PackageService;
import com.defersoft.gestion.infrastructure.adapter.out.persistence.entity.PackageEntity;
import com.defersoft.gestion.infrastructure.adapter.out.storage.MinioStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.util.List;

@RestController
@RequestMapping("/api/v1/packages")
@RequiredArgsConstructor
public class PackageController {
    
    private final PackageService packageService;
    private final MinioStorageService storageService;
    
    @PostMapping("/generate/{clientId}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER')")
    public ResponseEntity<PackageEntity> generatePackage(
            @PathVariable Long clientId,
            Authentication authentication) {
        Long generatedBy = (Long) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(packageService.generatePackage(clientId, generatedBy));
    }
    
    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<List<PackageEntity>> getPackagesByClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(packageService.getPackagesByClient(clientId));
    }
    
    @GetMapping("/{id}/download")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR', 'BROKER', 'CLIENT')")
    public ResponseEntity<Resource> downloadPackage(@PathVariable Long id) {
        try {
            PackageEntity packageEntity = packageService.getPackagesByClient(0L).stream()
                    .filter(p -> p.getId().equals(id))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Package not found"));
            
            // Descargar desde MinIO
            InputStream inputStream = storageService.downloadFile(
                    storageService.getPackagesBucket(), 
                    packageEntity.getFilePath());
            
            Resource resource = new InputStreamResource(inputStream);
            
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, 
                            "attachment; filename=\"" + packageEntity.getPackageName() + "\"")
                    .body(resource);
        } catch (Exception e) {
            throw new RuntimeException("Could not download package", e);
        }
    }
}
