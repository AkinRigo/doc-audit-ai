package com.akin.docaudit.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class IngestionServiceTest {

    @Test
    void shouldRejectInvalidTenantIdBeforeProcessingDocument() {
        TokenTextSplitter splitter = mock(TokenTextSplitter.class);
        VectorStore vectorStore = mock(VectorStore.class);
        IngestionService ingestionService = new IngestionService(splitter, vectorStore);

        assertThrows(IllegalArgumentException.class, () ->
                ingestionService.ingest("empresa alfa", "contrato.txt", "conteúdo")
        );

        verifyNoInteractions(splitter, vectorStore);
    }
}
