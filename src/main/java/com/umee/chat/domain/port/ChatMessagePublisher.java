package com.umee.chat.domain.port;

import com.umee.chat.domain.model.ChatMessage;

public interface ChatMessagePublisher {

    void publishToRoom(ChatMessage message);
}
