package com.umee.chat.domain.port;

import com.umee.chat.domain.model.ChatMessage;
import java.util.List;

public interface ChatMessageStore {

    ChatMessage save(ChatMessage message);

    List<ChatMessage> findRecentByRoom(String roomId, int limit);
}
