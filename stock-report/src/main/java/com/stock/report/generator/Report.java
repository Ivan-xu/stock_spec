package com.stock.report.generator;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Report implements Serializable {
    private String reportId;
    private String title;
    private ReportType type;
    private String content;
    private byte[] binaryData;
    private Map<String, Object> metadata;
    private LocalDateTime generatedAt;
    private String generatedBy;
    private ReportStatus status;
}
