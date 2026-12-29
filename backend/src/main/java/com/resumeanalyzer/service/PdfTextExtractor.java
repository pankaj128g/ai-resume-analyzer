package com.resumeanalyzer.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class PdfTextExtractor {

    public String extract(MultipartFile file) {

        try (var document = Loader.loadPDF(file.getBytes())) {

            String text = new PDFTextStripper().getText(document).trim();

            if (text.isBlank()) throw new IllegalArgumentException("No selectable text found. This project currently supports text-based PDFs, not scanned image PDFs.");
            return text;

        }
        catch (IllegalArgumentException ex)
        {
            throw ex;

        }
        catch (Exception ex) {
            ex.printStackTrace();
            throw new IllegalArgumentException(
                    "Unable to read PDF: " + ex.getMessage(), ex
            );
        }
    }
}
