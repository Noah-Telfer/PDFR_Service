package com.example.demo.service;

import org.springframework.stereotype.Service;

import com.example.demo.dto.PdfRequest;
import com.example.demo.dto.PdfResponse;
import com.example.demo.dto.PdfSummary;
import com.example.demo.model.PdfDocument;
import com.example.demo.repository.PdfRepository;

import java.util.Optional;
import java.util.List;
import java.util.Date;

import com.example.demo.util.AppLogger;

@Service
public class PdfService {
    private final PdfRepository pdfRepository;
    private final AppLogger logger;

    public PdfService(PdfRepository pdfRepository, AppLogger logger) {
        this.pdfRepository = pdfRepository;
        this.logger = logger;
    }


    // GET all summaries
    public List<PdfSummary> getAllPdfSummaries() {
        logger.logInfo("Fetching all PDF summaries");
        try {
            List<PdfSummary> summaries = pdfRepository.findAllSummaries()
                .stream()
                .map(projection -> new PdfSummary(
                    projection.getId(),
                    projection.getTitle(),
                    projection.getDescription(),
                    projection.getAuthor(),
                    projection.getCreateDateAndTime(),
                    projection.getUpdateDateAndTime()
                ))
                .toList();
            logger.logInfo("Successfully fetched all PDF summaries");
            return summaries;
        } catch (Exception e) {
            logger.logError(e);
            throw new RuntimeException("Error fetching PDF summaries", e);
        }
    }

    // GET specific PDF by ID
    public PdfResponse getPdf(String pdfId) {
        logger.logInfo("Fetching PDF with ID: " + pdfId);
        PdfDocument pdfDocument = pdfRepository.findById(pdfId)
            .orElseThrow(() -> new IllegalArgumentException("PDF with ID " + pdfId + " not found"));

        PdfResponse response = new PdfResponse();
        response.setId(pdfDocument.getId());
        response.setTitle(pdfDocument.getTitle());
        response.setAuthor(pdfDocument.getAuthor());
        response.setDescription(pdfDocument.getDescription());
        response.setBase64(pdfDocument.getBase64Content());
        response.setCreateDateAndTime(pdfDocument.getCreateDateAndTime());
        response.setUpdateDateAndTime(pdfDocument.getUpdateDateAndTime());

        logger.logResponse(response);
        return response;
    }

    // POST new PDF
    public PdfDocument createPdf(PdfRequest pdfRequest) {
        logger.logRequest(pdfRequest);
        PdfDocument pdf = new PdfDocument().toPdfDocument(pdfRequest);
        Date now = new Date();
        pdf.setCreateDateAndTime(now);
        pdf.setUpdateDateAndTime(now);
        return pdfRepository.save(pdf);
    }

    // POST (update) existing PDF
    public PdfDocument updatePdf(String id, PdfRequest pdfRequest) {
        logger.logInfo("Updating PDF with ID: " + id);
        return pdfRepository.findById(id).map(pdf -> {
            pdf.setTitle(pdfRequest.getTitle());
            pdf.setAuthor(pdfRequest.getAuthor());
            pdf.setDescription(pdfRequest.getDescription());
            pdf.setBase64Content(pdfRequest.getBase64Content());
            pdf.setUpdateDateAndTime(new Date());
            return pdfRepository.save(pdf);
        }).orElseThrow(() -> new IllegalArgumentException("PDF with ID " + id + " not found"));
    }

    // Misc CRUD methods
    public PdfDocument save(PdfDocument pdf) {
        return pdfRepository.save(pdf);
    }

    public Optional<PdfDocument> findById(String id) {
        return pdfRepository.findById(id);
    }

    public List<PdfDocument> findAll() {
        return pdfRepository.findAll();
    }

    public void deleteById(String id) {
        pdfRepository.deleteById(id);
    }

    public boolean existsByTitle(String title) {
        return !pdfRepository.findByTitleContainingIgnoreCase(title).isEmpty();
    }
}
