# Tech Stack & Overlying Services

```mermaid
%%{init: {"themeVariables": {"background":"#0b1220","primaryColor":"#0f1724","primaryTextColor":"#ffffff","secondaryColor":"#1f2937","tertiaryColor":"#4b5563","edgeLabelBackground":"#0b1220"}}}%%
flowchart LR
  subgraph Client Layer
    A[Web / Mobile Client]
  end

  subgraph Edge/Delivery
    CDN["CDN (optional)"]
    S3["S3 / Object Store (optional)"]
  end

  subgraph Backend
    SB[Spring Boot App]
    WS["WebSocket (STOMP) Endpoint /ws"]
    API["REST API /api/media"]
    MSG[SimpMessagingTemplate]
    STORE[InMemoryChatMessageStore]
    LOCAL[LocalGifStorageService]
  end

  A -->|"HTTP Upload"| API
  API -->|"store GIF"| LOCAL
  LOCAL -->|"serve URL"| A
  A -->|"STOMP msg (gifUrl)"| WS
  WS -->|"invoke"| SB
  SB --> MSG
  MSG -->|"broadcast"| A
  LOCAL --- S3
  S3 --- CDN
  classDef optional fill:#111827,stroke:#ffffff,stroke-width:2,stroke-dasharray: 2 2,color:#ffffff
  classDef defaultNodes fill:#0f1724,stroke:#ffffff,stroke-width:2,color:#ffffff
  class S3,CDN optional
```

## Explanation

- Spring Boot (embedded Tomcat) runs the HTTP server and STOMP/WebSocket endpoints.
- STOMP over WebSocket (`/ws`) provides bidirectional, low-latency messaging for metadata and events.
- `SimpMessagingTemplate` is used for server-side fanout to topic destinations.
- Binary GIF data is handled by the `REST API /api/media` and stored locally (or in S3/minio in production).
- A CDN or object store is recommended for production-scale delivery of GIFs.
