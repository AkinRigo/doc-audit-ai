package com.akin.docaudit.service;

import com.akin.docaudit.dto.response.AuditAnswerResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RagQueryService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagQueryService(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    public AuditAnswerResponse ask(String tenantId, String question) {
        TenantIdValidator.validate(tenantId);

        SearchRequest searchRequest = SearchRequest.builder()
                .query(question)
                .topK(4)
                .similarityThreshold(0.70)
                .filterExpression("tenant_id == '" + tenantId + "'")
                .build();

        List<Document> relevantChunks = vectorStore.similaritySearch(searchRequest);

        if (relevantChunks == null || relevantChunks.isEmpty()) {
            return new AuditAnswerResponse(
                    "Não encontrei informações nos documentos deste tenant para responder à pergunta.",
                    false,
                    0.0,
                    List.of()
            );
        }

        String context = relevantChunks.stream()
                .map(doc -> "[Fonte: " + doc.getMetadata().getOrDefault("source", "desconhecida") + "]\n" + doc.getText())
                .collect(Collectors.joining("\n\n---\n\n"));

        return chatClient.prompt()
                .system("""
                        Você é um auditor técnico. Responda à pergunta do usuário utilizando EXCLUSIVAMENTE
                        os trechos fornecidos no bloco CONTEXTO abaixo.
                        Regras obrigatórias:
                        - Nunca invente dados ou use conhecimento externo.
                        - Se o contexto não responder completamente, defina foundInContext como false.
                        - Liste em citedSources apenas os nomes das fontes presentes no contexto usado.

                        CONTEXTO:
                        """ + context)
                .user(question)
                .call()
                .entity(AuditAnswerResponse.class);
    }

}