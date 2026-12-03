package com.akin.docaudit.dto.response;

import java.util.List;

public record AuditAnswerResponse(
        String answer,
        boolean foundInContext,
        double confidenceScore,
        List<String> citedSources
) {}