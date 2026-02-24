# Communication Dataflow and Package Responsibilities

```mermaid
%%{init: {"themeVariables": {"background":"#0b1220","primaryColor":"#0f1724","primaryTextColor":"#ffffff","secondaryColor":"#1f2937","tertiaryColor":"#4b5563","edgeLabelBackground":"#0b1220"}}}%%
flowchart TD
  subgraph Client
    C1[Select GIF & upload]
    C2[Send STOMP /app/chat.sendGif]
    C3["Subscribe /topic/rooms.{roomId}.gigs"]
  end

  subgraph HTTP
    MController["MediaController (/api/media/upload)"]
    LocalService[LocalGifStorageService]
  end

  subgraph STOMP
    StompCtrl[ChatStompController]
    Service[ChatMessagingService]
    Store[InMemoryChatMessageStore]
    Publisher[StompRoomMessagePublisher]
  end

  C1 -->|"multipart POST"| MController
  MController -->|"saveGif()"| LocalService
  LocalService -->|"returns URL"| MController
  MController -->|"HTTP response (gifUrl)"| C1

  C2 -->|"STOMP"| StompCtrl
  StompCtrl -->|"resolveSenderId and build command"| Service
  Service -->|"save metadata"| Store
  Service -->|"publishToRoom"| Publisher
  Publisher -->|"SimpMessagingTemplate.convertAndSend"| C3

  classDef controllers fill:#0b1220,stroke:#ffffff,stroke-width:2,color:#ffffff
  classDef services fill:#0f1724,stroke:#ffffff,stroke-width:2,color:#ffffff
  class MController,StompCtrl controllers
  class LocalService,Service,Store,Publisher services
```

## Package responsibilities (why they matter)

- `com.umee.chat.domain` — core business model and port interfaces (e.g., [ChatMessage](src/main/java/com/umee/chat/domain/model/ChatMessage.java)). This layer is independent of delivery mechanisms and represents the canonical message shape and validation rules.
- `com.umee.chat.application` — use-case interfaces and application services (e.g., [ChatMessagingService](src/main/java/com/umee/chat/application/service/ChatMessagingService.java)). This orchestrates domain operations: persist metadata and dispatch messages.
- `com.umee.chat.infrastructure` — adapters that translate inbound/outbound transport to use-cases and ports (e.g., [ChatStompController](src/main/java/com/umee/chat/infrastructure/websocket/ChatStompController.java), [StompRoomMessagePublisher](src/main/java/com/umee/chat/infrastructure/messaging/StompRoomMessagePublisher.java), [InMemoryChatMessageStore](src/main/java/com/umee/chat/infrastructure/storage/InMemoryChatMessageStore.java)). Infrastructure ties the app to concrete transports and storage.
- `com.umee.chat.config` — wiring and cross-cutting configuration beans (e.g., [WebSocketMessagingConfig](src/main/java/com/umee/chat/config/WebSocketMessagingConfig.java)).

Keeping this separation helps with testability, replacing components (swap InMemory store with DB, swap local storage with S3), and clear ownership of responsibilities when the system scales.
