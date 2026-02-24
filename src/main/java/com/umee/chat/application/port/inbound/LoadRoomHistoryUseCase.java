package com.umee.chat.application.port.inbound;

import com.umee.chat.domain.model.ChatMessage;
import java.util.List;

public interface LoadRoomHistoryUseCase {

    List<ChatMessage> loadRecent(String roomId, int limit);
}
