package com.umee.chat.infrastructure.websocket.mapper;

import com.umee.chat.domain.model.ChatMessage;
import com.umee.chat.infrastructure.websocket.dto.GifMessagePayload;

public final class ChatMessageMapper {

    private ChatMessageMapper() {
    }

    public static GifMessagePayload toPayload(ChatMessage message) {
        return new GifMessagePayload(
            message.id(),
            message.roomId(),
            message.senderId(),
            message.gifUrl(),
            message.caption(),
            message.sentAt()
        );
    }
}
