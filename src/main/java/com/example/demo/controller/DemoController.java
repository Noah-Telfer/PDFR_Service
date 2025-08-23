package com.example.demo.controller;


import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.demo.dto.PdfResponse;
import com.example.demo.dto.PdfRequest;
import com.example.demo.dto.PdfSummary;
import com.example.demo.service.PdfService;
import java.util.List;
import com.example.demo.util.AppLogger;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.Span;

@RestController
@RequestMapping("/api")
public class DemoController {

    private final PdfService pdfService;
    private final AppLogger logger;
    private final Tracer tracer;

    public DemoController(PdfService pdfService, AppLogger logger, Tracer tracer) {
        this.pdfService = pdfService;
        this.logger = logger;
        this.tracer = tracer;
    }


    // Fix me 
    @GetMapping("/test-trace")
public String testTrace() {
    Span span = tracer.nextSpan().name("test-span").start();
    try (Tracer.SpanInScope scope = tracer.withSpan(span)) {
        logger.logInfo("Inside test span");
        return "Traced!";
    } finally {
        span.end();
    }
}

@GetMapping("/auto-trace")
public String autoTrace() {
    Span current = tracer.currentSpan();
    logger.logInfo("Current span ID: " + (current != null ? current.context().spanId() : "no span"));
    return "Auto-traced!";
}
    // end fix me
    @GetMapping("/pdf")
    public Object getPDFFile(@RequestParam(value = "id", required = false) String pdfId) {

        if (pdfId != null && !pdfId.isEmpty()) {
            return pdfService.getPdf(pdfId); // returns PdfResponse
        } else {
            return pdfService.getAllPdfSummaries(); // returns List<PdfSummary>
        }
    }

    @PostMapping("/pdf")
    public String postMethodName(
        @RequestBody PdfRequest pdfRequest
        ) {
        //TODO: process POST request
        
        if (pdfRequest == null) {
            return "Invalid request";
        }
        logger.logRequest(pdfRequest); // Log the request details
        // Here you would typically save the PDF request to a database or process it
        // For now, we will just return a success message   
        return pdfService.createPdf(pdfRequest).getId(); // returns the ID of the created PDF document
    }
    
}

