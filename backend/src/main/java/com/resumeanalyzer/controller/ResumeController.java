package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.service.ResumeService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resumes")
@CrossOrigin(origins = "http://localhost:5173")
public class ResumeController {

    private final ResumeService service;
    public ResumeController(ResumeService service) {
        this.service = service;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AnalysisResponse analyze(@RequestPart("file") MultipartFile file,
                                    @RequestPart("targetRole") String targetRole) {
        return service.analyze(file, targetRole);
    }
    @GetMapping public List<AnalysisResponse> history() {
        return service.history();
    }

    @GetMapping("/{id}") public AnalysisResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @DeleteMapping("/{id}") public Map<String, String> delete(@PathVariable Long id) {
        service.delete(id);
        return Map.of("message", "Analysis deleted successfully");
    }
}
