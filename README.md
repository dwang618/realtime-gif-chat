# Realtime GIF Chat Backend (Spring Boot + WebSocket/STOMP)

This repository contains an early backend skeleton for a realtime GIF chat system, structured with strict layered architecture.

## Current Realtime Stack (What powers bidirectional chat now)

- **Runtime**: Java 21 + Spring Boot 4
- **Realtime transport**: Spring WebSocket with STOMP broker (`spring-boot-starter-websocket`)
- **WebSocket endpoint**: `/ws` (SockJS fallback enabled)
- **Message routing**:
  - Client -> server: `/app/**`
  - Server -> room fanout: `/topic/**`
  - Server -> user-specific replies: `/user/queue/**`
- **Broker mode**: In-process simple broker (`/topic`, `/queue`)
- **Application orchestration**: `ChatMessagingService` use-case service
- **Fanout adapter**: `SimpMessagingTemplate` via `StompRoomMessagePublisher`
- **Persistence (current)**: in-memory room buffer (`InMemoryChatMessageStore`)
- **Media strategy**: GIF bytes over HTTP upload, GIF URL over STOMP (no binary frames in chat socket)

## Architecture

- `com.umee.chat.domain`
  - Core business model and outbound ports (`ChatMessage`, `ChatMessageStore`, `ChatMessagePublisher`)
- `com.umee.chat.application`
  - Use-case interfaces and orchestration (`SendGifMessageUseCase`, `LoadRoomHistoryUseCase`, `ChatMessagingService`)
- `com.umee.chat.infrastructure`
  - Adapters for delivery and persistence (`ChatStompController`, `StompRoomMessagePublisher`, `InMemoryChatMessageStore`)
- `com.umee.chat.config`
  - Runtime wiring (`WebSocketMessagingConfig`, core beans)

## Realtime Messaging Contract

### STOMP endpoint

- Handshake endpoint: `/ws`
- Application destinations (client sends): `/app/**`
- Topic destinations (server broadcasts): `/topic/**`
- User queue destinations (server replies): `/user/queue/**`

### Send GIF message

- Client destination: `/app/chat.sendGif`
- Payload:

```json
{
  "roomId": "room-1",
  "senderId": "alice",
  "gifUrl": "https://media.giphy.com/media/3oEjI6SIIHBdRxXI40/giphy.gif",
  "caption": "hello"
}
```

- Server broadcast destination: `/topic/rooms.{roomId}.gifs`

### Upload GIF media (HTTP)

- Endpoint: `POST /api/media/upload` (`multipart/form-data`)
- Form field: `file`
- Validation:
  - GIF only (`.gif` and `image/gif`)
  - Max size 10MB (configurable)
- Response:

```json
{
  "url": "http://localhost:8080/api/media/files/4a6d4af6-20f9-405e-ac08-2f9c65643a8a.gif",
  "fileName": "4a6d4af6-20f9-405e-ac08-2f9c65643a8a.gif",
  "sizeBytes": 345678
}
```

- Retrieval endpoint: `GET /api/media/files/{fileName}`

### Load room history

- Client destination: `/app/chat.history`
- Payload:

```json
{
  "roomId": "room-1",
  "limit": 20
}
```

- Server reply destination (user-specific): `/user/queue/history`

## Local run

For full startup, test, and smoke-test instructions see [docs/STARTUP.md](docs/STARTUP.md)

## Diagrams

The diagrams for the tech stack and communication dataflow are in the `docs/` folder for easier editing and viewing:

- Tech stack: [docs/tech-stack.md](docs/tech-stack.md)
- Communication dataflow: [docs/dataflow.md](docs/dataflow.md)


## Recommended client flow for GIF chat

1. Client uploads GIF via `POST /api/media/upload`.
2. Backend stores file and returns `url`.
3. Client sends STOMP message to `/app/chat.sendGif` with `gifUrl` set to that `url`.
4. Backend persists metadata and broadcasts to `/topic/rooms.{roomId}.gifs`.
5. Subscribers render the GIF via HTTP URL.

## Diagrams

The diagrams for the tech stack and communication dataflow are maintained as separate docs for easier viewing and editing:

- Tech stack: [docs/tech-stack.md](docs/tech-stack.md)
- Communication dataflow + package responsibilities: [docs/dataflow.md](docs/dataflow.md)

### Package overview (significance)

- **com.umee.chat.domain** — core business model and port interfaces. Contains the canonical `ChatMessage` model and input/output port interfaces used by the application core. See [ChatMessage](src/main/java/com/umee/chat/domain/model/ChatMessage.java).
- **com.umee.chat.application** — application use-cases and orchestration. Use-case services (for example, [ChatMessagingService](src/main/java/com/umee/chat/application/service/ChatMessagingService.java)) implement business flows and call ports in `domain`.
- **com.umee.chat.infrastructure** — adapters and concrete implementations that bridge the app to transport and storage. Examples:
  - STOMP/WebSocket controller: [ChatStompController](src/main/java/com/umee/chat/infrastructure/websocket/ChatStompController.java)
  - STOMP publisher adapter: [StompRoomMessagePublisher](src/main/java/com/umee/chat/infrastructure/messaging/StompRoomMessagePublisher.java)
  - In-memory message store: [InMemoryChatMessageStore](src/main/java/com/umee/chat/infrastructure/storage/InMemoryChatMessageStore.java)
  - Media HTTP controller: [MediaController](src/main/java/com/umee/chat/infrastructure/http/MediaController.java)
- **com.umee.chat.config** — configuration and wiring (e.g., [WebSocketMessagingConfig](src/main/java/com/umee/chat/config/WebSocketMessagingConfig.java)).

This separation enables easy replacement of adapters (swap local storage for S3, replace the in-memory store with a DB) without changing domain logic.
## Next implementation milestones

1. Add authentication and derive `senderId` from authenticated principal only.
2. Replace in-memory broker/store for horizontal scale (Redis/Kafka + persistent DB).
3. Add GIF provider integration (e.g., GIPHY/Tenor metadata normalization).
4. Add JWT auth for REST + STOMP handshake/interceptors.
5. Add moderation and rate-limiting policies.
6. Add integration tests for STOMP and media upload flow.
