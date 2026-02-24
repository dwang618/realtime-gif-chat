package com.umee.chat.infrastructure.messaging;

import com.umee.chat.domain.model.ChatMessage;
import com.umee.chat.domain.port.ChatMessagePublisher;
import com.umee.chat.infrastructure.websocket.dto.GifMessagePayload;
import com.umee.chat.infrastructure.websocket.mapper.ChatMessageMapper;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class StompRoomMessagePublisher implements ChatMessagePublisher {

    private static final String ROOM_TOPIC_TEMPLATE = "/topic/rooms.%s.gifs";

    private final SimpMessagingTemplate messagingTemplate;

    public StompRoomMessagePublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public void publishToRoom(ChatMessage message) {
        String destination = ROOM_TOPIC_TEMPLATE.formatted(message.roomId());
        GifMessagePayload payload = ChatMessageMapper.toPayload(message);
        messagingTemplate.convertAndSend(destination, payload);
    }
}
