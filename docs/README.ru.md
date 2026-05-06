# AiChief

<p align="center">
	<img src="https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white" />
	<img src="https://img.shields.io/badge/Spring_Boot-4.0.6-6DB33F?logo=springboot&logoColor=white" />
	<img src="https://img.shields.io/badge/React-18.3.1-61DAFB?logo=react&logoColor=black" />
  <img src="https://img.shields.io/badge/Telegram-Mini_App-26A5E4?logo=telegram&logoColor=white" />
  <img src="https://img.shields.io/badge/PostgreSQL-18-4169E1?logo=postgresql&logoColor=white" />
	<img src="https://img.shields.io/badge/MinIO-9.0.0-CF313D?logo=minio&logoColor=white" />
</p>

Telegram Mini App для генерации рецептов из ингредиентов. Пользователь передаёт ингредиенты через фото или текст, а AI-ассистент собирает рецепт, сохраняя контекст диалога и позволяя уточнять детали.

English version of README: [../README.md](../README.md)

## Ключевые возможности:

- Генерация рецептов по тексту или изображению
- Распознавание ингредиентов с помощью AI
- Постоянный контекст для каждого чата
- Уточнение рецепта в ходе диалога
- История переписки
- Интеграция с Telegram Mini App
- Автоматическая локализация интерфейса на основе языка Telegram-клиента
- Swagger/OpenAPI документация в `/docs`

## Технологии:

- Backend: Kotlin, Spring Boot
- AI: OpenRouter API (отдельные text и vision агенты)
- Bot: Telegram long-polling на Kotlin
- Frontend: React + Vite
- Storage: PostgreSQL + MinIO

## Скриншоты

<p align="center">
  <img src="img/bot.png" width="30%" />
  <img src="img/app.png" width="30%" />
  <img src="img/chat.png" width="30%" />
</p>

## Демо

<details>
<summary><strong>Демо генерации рецепта</strong></summary>
<br>
<p align="center">
  <img src="img/demo.gif" alt="AiChief demo" width="30%"/>
</p>
</details>

## Архитектура

<details>
<summary><strong>Архитектура системы</strong></summary>

<br>

```mermaid
%%{init: {'theme':'neutral'}}%%
flowchart LR
	U[Telegram Mini App / Frontend] -->|initData| AUTH[POST /user/auth]
	U -->|JWT| ME[GET /user/me]
	U -->|список чатов, чтение чата, отправка сообщения| CHAT[ChatController]

	subgraph Backend[Spring Boot backend]
		AUTH --> TA[TelegramAuthService]
		TA --> TS[Проверка подписи Telegram]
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

		MS -->|если прикреплено изображение| VS[VisionService]
		VS --> IC[ImageCompressor]
		IC --> ORV[OpenRouter vision model]

		MS --> CTX[ChatContextService]
		CTX --> C[(chat.context JSON)]
		MS --> PB[PromptBuilder]
		PB --> CTX
		PB --> HIST[Последние сообщения чата]
		PB --> LM[LlmService]
		LM --> ORT[OpenRouter text model]
		LM --> LR[LlmResult JSON + tool]
		LR --> UPU[ChatContextUpdater]
		UPU --> C

		MS --> MEG[(Сообщение ассистента)]
		MS --> CH[(Сущность Chat: name, lastMessageDate)]
	end

	MINIO --> OBJ[(Файлы изображений)]
	UR --> DB[(PostgreSQL)]
	CR --> DB
	MR --> DB
	FR --> DB
	C --> DB
```
</details>

<details>
<summary><strong>Диаграмма последовательности обработки сообщений</strong></summary>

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
	FS-->>API: ссылка на загруженный файл
	API->>DB: сохранить File entity + objectKey
	API->>VS: extractIngredients(image bytes)
	VS->>LLM: vision request
	LLM-->>VS: JSON с ингредиентами
	VS-->>API: распознанные ингредиенты
	API->>CTX: load chat.context
	CTX-->>API: текущий ChatContext
	API->>PB: build(context, recent messages)
	PB-->>API: LlmMessage[]
	API->>LLM: generate(messages)
	LLM-->>API: LlmResult(text, tool)
	API->>CTX: apply tool + save chat.context
	API->>DB: save user message, agent message, chat metadata
	API-->>U: SendMessageResponse(agentMessage)
```
</details>

## Предварительные требования

- Docker и Docker Compose
- JDK 25 для backend и bot
- Node.js 18+ для frontend

## Конфигурация

Нужные переменные окружения:

- `OPENROUTER_API_KEY` – API key для OpenRouter
- `TELEGRAM_BOT_TOKEN` – токен Telegram-бота
- `MINIAPP_URL` – **обязательно HTTPS URL** (бот не сможет отправить ссылку на Mini App и зарегистрировать её без него)

Скопируйте пример env-файла и заполните значения:

```bash
cp .env.example .env
```

## Быстрый старт

**Через Docker Compose:**
```bash
docker compose up --build
```

Сервисы:
- Backend: `http://localhost:8080`
- Frontend: `http://localhost:5173`
- PostgreSQL: `localhost:5432`
- MinIO: `localhost:9000`

## Тестирование

```bash
cd backend && ./gradlew test
cd bot && ./gradlew test
```

## Структура проекта

```
.
├── backend/           # Spring Boot API
├── bot/               # Telegram bot (long-polling)
├── frontend/          # React Mini App
└── docker-compose.yml
```