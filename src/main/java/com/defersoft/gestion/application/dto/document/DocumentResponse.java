package com.defersoft.gestion.application.dto.document;

import com.defersoft.gestion.domain.model.DocumentStatus;
import com.defersoft.gestion.domain.model.DocumentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private Long clientId;
    private DocumentType documentType;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String mimeType;
    private DocumentStatus status;
    private LocalDateTime uploadDate;
    private Long reviewedBy;
    private LocalDateTime reviewedAt;
    private String rejectionReason;
    private LocalDate expiryDate;
    private String notes;
}
