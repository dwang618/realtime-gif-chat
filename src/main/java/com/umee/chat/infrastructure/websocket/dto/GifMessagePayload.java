package com.umee.chat.infrastructure.websocket.dto;

import java.time.Instant;

public record GifMessagePayload(
    String id,
    String roomId,
    String senderId,
    String gifUrl,
    String caption,
    Instant sentAt
) {
}
