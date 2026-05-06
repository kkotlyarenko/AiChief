# AiChief

<p align="center">
	<img src="https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white" />
	<img src="https://img.shields.io/badge/Spring_Boot-4.0.6-6DB33F?logo=springboot&logoColor=white" />
	<img src="https://img.shields.io/badge/React-18.3.1-61DAFB?logo=react&logoColor=black" />
  <img src="https://img.shields.io/badge/Telegram-Mini_App-26A5E4?logo=telegram&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white" />
	<img src="https://img.shields.io/badge/MinIO-9.0.0-CF313D?logo=minio&logoColor=white" />
</p>

A Telegram Mini App for generating recipes from ingredients. Users provide ingredients via photo or text, and an AI assistant generates recipes while maintaining conversation context and allowing refinement of details.

Русская версия README: [docs/README.ru.md](docs/README.ru.md)

## Features

- Recipe generation from text or image input
- AI-powered ingredient recognition
- Persistent per-chat context
- Recipe refinement through conversation
- Chat history management
- Telegram Mini App integration
- Automatic UI localization using Telegram client language
- Swagger/OpenAPI documentation at `/docs`

## Tech Stack

- Backend: Kotlin, Spring Boot
- AI: OpenRouter API (dual text and vision agents)
- Bot: Kotlin Telegram long-polling
- Frontend: React + Vite
- Storage: PostgreSQL + MinIO

## Screenshots

<p align="center">
  <img src="docs/img/bot.png" width="30%" />
  <img src="docs/img/app.png" width="30%" />
  <img src="docs/img/chat.png" width="30%" />
</p>

## Demo

<details>
<summary><strong>Watch recipe generation flow</strong></summary>
<br>
<p align="center">
  <img src="docs/img/demo.gif" alt="AiChief demo" width="30%"/>
</p>
</details>

## Architecture

<details>
<summary><strong>System architecture</strong></summary>

<br>

```mermaid
%%{init: {'theme':'neutral'}}%%
flowchart LR
	U[Telegram Mini App / Frontend] -->|initData| AUTH[POST /user/auth]
	U -->|JWT| ME[GET /user/me]
	U -->|chat list, chat read, send message| CHAT[ChatController]

	subgraph Backend[Spring Boot Backend]
		AUTH --> TA[TelegramAuthService]
		TA --> TS[Telegram signature validation]
		TA --> US[UserService]
		US --> UR[(UserRepository / PostgreSQL)]
		AUTH --> JWT[JwtService]
		JWT --> JT[(JWT token)]

		CHAT --> CS[ChatService]
		CHAT --> MS[MessageService]

		CS --> CR[(ChatRepository / PostgreSQL)]
		CS --> MR[(MessageRepository / PostgreSQL)]
		CS --> MINIO[MinioStorageService]

		MS --> FR[(FileRepository / PostgreSQL)]
		MS --> FS[FileStorageService]
		FS --> MINIO

		MS -->|if image attached| VS[VisionService]
		VS --> IC[ImageCompressor]
		IC --> ORV[OpenRouter vision model]

		MS --> CTX[ChatContextService]
		CTX --> C[(chat.context JSON)]
		MS --> PB[PromptBuilder]
		PB --> CTX
		PB --> HIST[Recent chat messages]
		PB --> LM[LlmService]
		LM --> ORT[OpenRouter text model]
		LM --> LR[LlmResult JSON + tool]
		LR --> UPU[ChatContextUpdater]
		UPU --> C

		MS --> MEG[(Agent message)]
		MS --> CH[(Chat entity: name, lastMessageDate)]
	end

	MINIO --> OBJ[(Image files)]
	UR --> DB[(PostgreSQL)]
	CR --> DB
	MR --> DB
	FR --> DB
	C --> DB
```
</details>

<details>
<summary><strong>Message flow sequence diagram</strong></summary>

```mermaid
%%{init: {'theme':'neutral'}}%%
sequenceDiagram
	autonumber
	participant U as Telegram Mini App / Frontend
	participant API as ChatController / MessageService
	participant FS as FileStorageService
	participant MINIO as MinIO
	participant VS as VisionService
	participant CTX as ChatContextService
	participant PB as PromptBuilder
	participant LLM as OpenRouterService
	participant DB as PostgreSQL

	U->>API: sendMessage(chatId, text, image)
	API->>FS: uploadBytes(image)
	FS->>MINIO: putObject(bytes)
	MINIO-->>FS: objectKey
	FS-->>API: uploaded file reference
	API->>DB: persist File entity + objectKey
	API->>VS: extractIngredients(image bytes)
	VS->>LLM: vision request
	LLM-->>VS: ingredient JSON
	VS-->>API: detected ingredients
	API->>CTX: load chat.context
	CTX-->>API: current ChatContext
	API->>PB: build(context, recent messages)
	PB-->>API: LlmMessage[]
	API->>LLM: generate(messages)
	LLM-->>API: LlmResult(text, tool)
	API->>CTX: apply tool + save chat.context
	API->>DB: save user message, agent message, chat metadata
	API-->>U: SendMessageResponse(agentMessage)
```
</details>

## Prerequisites

- Docker & Docker Compose
- JDK 25 (backend and bot)
- Node.js 18+ (frontend)

## Configuration

Environment variables required:

- `OPENROUTER_API_KEY` – OpenRouter API key
- `TELEGRAM_BOT_TOKEN` – Telegram bot token
- `MINIAPP_URL` – **HTTPS URL is mandatory** (bot cannot send Mini App link or register without it)

Copy environment examples and fill in values:

```bash
cp .env.example .env
```

## Quick Start

**With Docker Compose:**
```bash
docker compose up --build
```

Services:
- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- PostgreSQL: `localhost:5432`
- MinIO: `localhost:9000`

## Testing

```bash
cd backend && ./gradlew test
cd bot && ./gradlew test
```

## Project Structure

```
.
├── backend/           # Spring Boot API
├── bot/              # Telegram bot (long-polling)
├── frontend/         # React Mini App
└── docker-compose.yml
```
