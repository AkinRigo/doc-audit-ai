package com.akin.docaudit.service;

import com.akin.docaudit.dto.response.AuditAnswerResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RagQueryServiceTest {

    @Mock
    private VectorStore vectorStore;

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    private RagQueryService ragQueryService;

    @BeforeEach
    void setUp() {
        ragQueryService = new RagQueryService(vectorStore, chatClient);
    }

    @Test
    @DisplayName("Deve aplicar filtro de tenant_id na busca vetorial e não chamar a LLM quando não houver contexto")
    void shouldEnforceTenantFilterAndShortCircuitWhenNoDocumentsFound() {
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of());

        AuditAnswerResponse response = ragQueryService.ask("empresa-beta", "Qual a multa?");

        assertFalse(response.foundInContext());
        assertEquals(0.0, response.confidenceScore());
        assertTrue(response.citedSources().isEmpty());

        // Garante que o filtro de tenant foi passado ao VectorStore
        ArgumentCaptor<SearchRequest> captor = ArgumentCaptor.forClass(SearchRequest.class);
        verify(vectorStore).similaritySearch(captor.capture());

        var expectedFilter = new FilterExpressionBuilder().eq("tenant_id", "empresa-beta").build();
        assertEquals(expectedFilter, captor.getValue().getFilterExpression());

        // Garante economia de tokens e zero alucinação: LLM nunca foi acionada
        verifyNoInteractions(chatClient);
    }

    @Test
    @DisplayName("Deve consultar a LLM com o contexto recuperado do tenant e retornar resposta estruturada")
    void shouldReturnStructuredAnswerWhenTenantDocumentsAreFound() {
        Document doc = new Document(
                "Multa rescisória de 10% se cancelado com menos de 30 dias.",
                Map.of("tenant_id", "empresa-alfa", "filename", "politica-cancelamento.txt")
        );

        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(List.of(doc));
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);

        AuditAnswerResponse expected = new AuditAnswerResponse(
                "Será cobrada multa rescisória de 10%.",
                true,
                1.0,
                List.of("politica-cancelamento.txt")
        );
        when(callResponseSpec.entity(AuditAnswerResponse.class)).thenReturn(expected);

        AuditAnswerResponse actual = ragQueryService.ask("empresa-alfa", "Qual a multa?");

        assertTrue(actual.foundInContext());
        assertEquals(1.0, actual.confidenceScore());
        assertEquals(List.of("politica-cancelamento.txt"), actual.citedSources());
        verify(chatClient).prompt();
    }

    @Test
    @DisplayName("Deve rejeitar tenantId com caracteres inválidos para evitar injeção na expressão de filtro")
    void shouldRejectInvalidTenantIdFormat() {
        assertThrows(IllegalArgumentException.class, () ->
                ragQueryService.ask("empresa-alfa' || tenant_id == 'outra", "Qual a multa?")
        );
        assertThrows(IllegalArgumentException.class, () ->
                ragQueryService.ask("", "Qual a multa?")
        );
        assertThrows(IllegalArgumentException.class, () ->
                ragQueryService.ask(null, "Qual a multa?")
        );

        verifyNoInteractions(vectorStore);
        verifyNoInteractions(chatClient);
    }
}