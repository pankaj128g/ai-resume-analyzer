package com.resumeanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.entity.ResumeAnalysis;
import com.resumeanalyzer.repository.ResumeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@Service
public class ResumeService {

    private final ResumeRepository repository;
    private final PdfTextExtractor extractor;
    private final GeminiService gemini;
    private final ObjectMapper mapper;

    public ResumeService(ResumeRepository repository,
                         PdfTextExtractor extractor,
                         GeminiService gemini,
                         ObjectMapper mapper) {

        this.repository = repository;
        this.extractor = extractor;
        this.gemini = gemini;
        this.mapper = mapper;
    }

    @Transactional
    public AnalysisResponse analyze(MultipartFile file, String targetRole) {

        if (file == null || file.isEmpty()) throw new IllegalArgumentException("Please select a PDF resume.");

        String originalName = file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename();

        if (!"application/pdf".equalsIgnoreCase(file.getContentType()) && !originalName.toLowerCase().endsWith(".pdf"))
            throw new IllegalArgumentException("Only PDF files are supported.");

        if (targetRole == null || targetRole.isBlank()) throw new IllegalArgumentException("Target role is required.");

        String text = extractor.extract(file);

        String result = gemini.analyze(text, targetRole.trim());

        try {
            JsonNode json = mapper.readTree(result);
            ResumeAnalysis entity = new ResumeAnalysis();
            entity.setFileName(originalName);
            entity.setCandidateName(json.path("candidateName").asText("Unknown"));
            entity.setTargetRole(targetRole.trim());
            entity.setScore(Math.max(0, Math.min(100, json.path("resumeScore").asInt(0))));
            entity.setResultJson(result);
            entity.setExtractedText(text);

            return toResponse(repository.save(entity));

        }

        catch (Exception ex)
        {
            throw new IllegalStateException("Could not save analysis result.", ex);

        }
    }

    @Transactional(readOnly = true)
    public List<AnalysisResponse> history() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public AnalysisResponse get(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Analysis not found: " + id)));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) throw new IllegalArgumentException("Analysis not found: " + id);

        repository.deleteById(id);
    }
    private AnalysisResponse toResponse(ResumeAnalysis e) {
        return new AnalysisResponse(e.getId(),
                e.getFileName(),
                e.getCandidateName(),
                e.getTargetRole(),
                e.getScore(),
                e.getResultJson(),
                e.getCreatedAt());
    }
}
