package com.example.demo.util;

import com.example.demo.dto.PdfRequest;
import com.example.demo.dto.PdfResponse;
import com.example.demo.dto.PdfSummary;
import io.micrometer.tracing.Tracer;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
/**
 * Utility class for structured logging with trace context.
 */
@Component
public class AppLogger {

    private static final Logger logger = LoggerFactory.getLogger(AppLogger.class);
    private final Tracer tracer;

    public AppLogger(Tracer tracer) {
        this.tracer = tracer;
    }

    @PostConstruct
    public void init() {
        logger.info("AppLogger initialized with tracing support.");
    }

    private void injectTracingContext() {
        if (tracer != null) {
            var span = tracer.currentSpan();
            if (span != null) {
                MDC.put("traceId", span.context().traceId());
                MDC.put("spanId", span.context().spanId());
            } else {
                MDC.put("traceId", "N/A");
                MDC.put("spanId", "N/A");
            }
        }
    }

    private void endSpan() {
        if (tracer != null) {
            var span = tracer.currentSpan();
            if (span != null) {
                span.end();
            }
        }
        MDC.clear();
    }   

    public void logRequest(PdfRequest request) {
        injectTracingContext();
        logger.info("Incoming PDF request: {}", request);
    }

    public void logResponse(PdfResponse response) {
        injectTracingContext();
        logger.info("Generated PDF response: {}", response);
        endSpan();

    }

    public void logSummary(PdfSummary summary) {
        injectTracingContext();
        logger.info("Returning PDF summary: {}", summary);
        endSpan();
    }

    public void logError(Exception e) {
        injectTracingContext();
        logger.error("Exception occurred: ", e);
    }

    public void logInfo(String message) {
        injectTracingContext();
        logger.info(message);
    }

    public void logDebug(String message) {
        injectTracingContext();
        logger.debug(message);
    }

    public void logWarn(String message) {
        injectTracingContext();
        logger.warn(message);
    }
}
