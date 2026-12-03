package com.akin.docaudit.controller;

import com.akin.docaudit.dto.request.AskQuestionRequest;
import com.akin.docaudit.dto.request.IngestDocumentRequest;
import com.akin.docaudit.dto.response.AuditAnswerResponse;
import com.akin.docaudit.service.IngestionService;
import com.akin.docaudit.service.RagQueryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/documents")
@Validated
public class DocumentController {

    private final IngestionService ingestionService;
    private final RagQueryService ragQueryService;

    public DocumentController(IngestionService ingestionService, RagQueryService ragQueryService) {
        this.ingestionService = ingestionService;
        this.ragQueryService = ragQueryService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> ingestDocument(
            @RequestHeader("X-Tenant-Id") @NotBlank String tenantId,
            @RequestBody @Valid IngestDocumentRequest request
    ) {
        int chunksCreated = ingestionService.ingest(tenantId, request.filename(), request.content());

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "status", "ingested",
                "tenantId", tenantId,
                "filename", request.filename(),
                "chunksCreated", chunksCreated
        ));
    }

    @PostMapping("/ask")
    public ResponseEntity<AuditAnswerResponse> askQuestion(
            @RequestHeader("X-Tenant-Id") @NotBlank String tenantId,
            @RequestBody @Valid AskQuestionRequest request
    ) {
        AuditAnswerResponse response = ragQueryService.ask(tenantId, request.question());
        return ResponseEntity.ok(response);
    }
}