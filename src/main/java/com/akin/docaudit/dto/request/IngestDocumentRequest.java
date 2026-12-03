package com.akin.docaudit.dto.request;

import jakarta.validation.constraints.NotBlank;

public record IngestDocumentRequest(
        @NotBlank(message = "filename é obrigatório") String filename,
        @NotBlank(message = "content é obrigatório") String content
) {}