package com.umee.chat.application.port.inbound;

import com.umee.chat.application.command.SendGifMessageCommand;
import com.umee.chat.domain.model.ChatMessage;

public interface SendGifMessageUseCase {

    ChatMessage sendGifMessage(SendGifMessageCommand command);
}
