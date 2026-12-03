# Doc Audit AI

<div align="center">

**Uma API de estudo para explorar RAG com Java, Spring Boot, Spring AI e pgvector.**

![Java](https://img.shields.io/badge/Java-21+-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring_AI-1.0-6DB33F?logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)
![pgvector](https://img.shields.io/badge/pgvector-0.8-4169E1)
![Testes](https://img.shields.io/badge/Testes-JUnit_5%20%7C%20Mockito-25A162?logo=junit5&logoColor=white)

</div>

---

## Sumário

- [Sobre o projeto](#sobre-o-projeto)
- [Como funciona](#como-funciona)
- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Pré-requisitos](#pré-requisitos)
- [Configuração e execução](#configuração-e-execução)
- [Endpoints](#endpoints)
- [Testes](#testes)

---

## Sobre o projeto

Este projeto nasceu como um estudo prático de **RAG (Retrieval-Augmented Generation)**. A ideia foi construir um fluxo simples para entender como receber documentos, encontrar trechos relevantes e usar esse contexto para responder perguntas.

Foi meu primeiro contato construindo um RAG. Usei ferramentas de IA como apoio na escrita do código, enquanto definia o comportamento esperado, acompanhava as decisões e testava os resultados para entender cada parte do fluxo.

## Como funciona

1. A API recebe o conteúdo de um documento e o identifica com um `tenantId`.
2. O conteúdo é dividido em trechos menores e armazenado no PostgreSQL com pgvector.
3. Na pergunta, a API busca os trechos semanticamente relevantes, filtrando pelo mesmo `tenantId`.
4. O Spring AI envia a pergunta e o contexto encontrado ao modelo, que retorna uma resposta estruturada com fontes citadas.

Se não encontrar contexto para responder, a API retorna essa informação sem chamar o modelo.

## Funcionalidades

- Ingerir documentos e dividi-los em trechos para busca vetorial.
- Consultar documentos por similaridade semântica.
- Filtrar ingestão e consulta pelo identificador do tenant.
- Validar o formato do `tenantId` antes de montar o filtro ou gravar os dados.
- Retornar resposta estruturada com indicação de contexto e fontes citadas.

## Tecnologias

| Tecnologia | Uso |
|---|---|
| **Java 21** | Linguagem do projeto |
| **Spring Boot 3.5** | Aplicação web e configuração |
| **Spring AI 1.0** | Integração com chat e embeddings |
| **Gemini** | Modelo de chat configurado como `gemini-3.5-flash-lite`; embeddings com `gemini-embedding-001` |
| **PostgreSQL 16 + pgvector** | Armazenamento e busca vetorial |
| **Flyway** | Migrações do schema do banco |
| **JUnit 5 + Mockito** | Testes unitários |
| **Postman** | Testes manuais dos endpoints |
| **Docker Compose** | Execução local do PostgreSQL com pgvector |

## Estrutura do projeto

```text
doc-audit-ai/
├── src/
│   ├── main/
│   │   ├── java/com/akin/docaudit/
│   │   │   ├── config/       # Configuração do Spring AI
│   │   │   ├── controller/   # Endpoints HTTP
│   │   │   ├── dto/          # Modelos de entrada e saída
│   │   │   ├── exception/    # Exceções e tratamento de erros
│   │   │   └── service/      # Ingestão, consulta RAG e validação
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/ # Migrações Flyway
│   └── test/java/com/akin/docaudit/service/
│       ├── IngestionServiceTest.java
│       └── RagQueryServiceTest.java
├── docker-compose.yml
└── pom.xml
```

## Pré-requisitos

- JDK 21 ou superior.
- Maven.
- Docker Desktop com Docker Compose.
- Uma chave de API do Google AI Studio para usar a Gemini API.

## Configuração e execução

### 1. Configure a chave da Gemini

Crie `src/.env` com sua chave:

```env
GEMINI_API_KEY=sua_chave_aqui
```

O arquivo `.env` contém uma credencial: não compartilhe nem o envie ao Git.

### 2. Inicie o PostgreSQL com pgvector

Na raiz do projeto:

```bash
docker compose up -d postgres
```

O Compose publica o PostgreSQL na porta `5434` do computador e mantém os dados no volume `pgdata`. A configuração da aplicação usa esse endereço.

### 3. Execute a aplicação

```bash
mvn spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

## Endpoints

Os endpoints de documentos recebem o tenant no cabeçalho `X-Tenant-Id`. Use o mesmo valor ao ingerir e consultar os documentos.

### Ingerir documento

`POST /api/v1/documents`

```http
X-Tenant-Id: empresa-alfa
Content-Type: application/json
```

```json
{
  "filename": "contrato.txt",
  "content": "Conteúdo do documento..."
}
```

### Perguntar sobre documentos

`POST /api/v1/documents/ask`

```http
X-Tenant-Id: empresa-alfa
Content-Type: application/json
```

```json
{
  "question": "Quais são as condições de cancelamento?"
}
```

A resposta inclui `answer`, `foundInContext`, `confidenceScore` e `citedSources`.

## Testes

O projeto tem **4 testes automatizados** com JUnit 5 e Mockito:

| Área | Cenários |
|---|---|
| **Ingestão** | Rejeita `tenantId` inválido antes de processar o documento |
| **Consulta RAG** | Aplica o filtro de tenant, retorna resposta com contexto e rejeita identificadores inválidos |

Execute os testes com:

```bash
mvn test
```

Também usei o Postman para testar manualmente a ingestão e as consultas à API.