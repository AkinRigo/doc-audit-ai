
package com.akin.docaudit.service;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
public class IngestionService {

    private final TokenTextSplitter tokenTextSplitter;
    private final VectorStore vectorStore;

    public IngestionService(TokenTextSplitter tokenTextSplitter, VectorStore vectorStore) {
        this.tokenTextSplitter = tokenTextSplitter;
        this.vectorStore = vectorStore;
    }

    public int ingest(String tenantId, String filename, String rawContent) {
        TenantIdValidator.validate(tenantId);

        Document baseDocument = new Document(rawContent, Map.of(
                "tenant_id", tenantId,
                "source", filename,
                "ingested_at", Instant.now().toString()
        ));

        List<Document> chunks = tokenTextSplitter.apply(List.of(baseDocument));
        vectorStore.add(chunks);

        return chunks.size();
    }
}