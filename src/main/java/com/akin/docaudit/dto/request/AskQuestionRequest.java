package com.akin.docaudit.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AskQuestionRequest(
        @NotBlank(message = "question é obrigatório") String question
) {}