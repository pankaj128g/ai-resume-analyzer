package com.resumeanalyzer.dto;

import java.time.LocalDateTime;

public record AnalysisResponse(Long id, String fileName, String candidateName,
        String targetRole, Integer score, String resultJson, LocalDateTime createdAt) {

}
