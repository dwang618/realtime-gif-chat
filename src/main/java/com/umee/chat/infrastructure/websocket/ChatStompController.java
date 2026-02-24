package com.umee.chat.infrastructure.websocket;

import com.umee.chat.application.command.SendGifMessageCommand;
import com.umee.chat.application.port.inbound.LoadRoomHistoryUseCase;
import com.umee.chat.application.port.inbound.SendGifMessageUseCase;
import com.umee.chat.domain.model.ChatMessage;
import com.umee.chat.infrastructure.websocket.dto.RoomHistoryRequest;
import com.umee.chat.infrastructure.websocket.dto.SendGifMessageRequest;
import com.umee.chat.infrastructure.websocket.mapper.ChatMessageMapper;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatStompController {

    private final SendGifMessageUseCase sendGifMessageUseCase;
    private final LoadRoomHistoryUseCase loadRoomHistoryUseCase;
    private final SimpMessagingTemplate messagingTemplate;
    private final int historyDefaultLimit;

    public ChatStompController(
        SendGifMessageUseCase sendGifMessageUseCase,
        LoadRoomHistoryUseCase loadRoomHistoryUseCase,
        SimpMessagingTemplate messagingTemplate,
        @Value("${app.chat.history-default-limit:20}") int historyDefaultLimit
    ) {
        this.sendGifMessageUseCase = sendGifMessageUseCase;
        this.loadRoomHistoryUseCase = loadRoomHistoryUseCase;
        this.messagingTemplate = messagingTemplate;
        this.historyDefaultLimit = historyDefaultLimit;
    }

    @MessageMapping("/chat.sendGif")
    public void sendGif(@Valid @Payload SendGifMessageRequest request, Principal principal) {
        String senderId = resolveSenderId(request.senderId(), principal);

        SendGifMessageCommand command = new SendGifMessageCommand(
            request.roomId(),
            senderId,
            request.gifUrl(),
            request.caption()
        );

        sendGifMessageUseCase.sendGifMessage(command);
    }

    @MessageMapping("/chat.history")
    public void loadHistory(@Valid @Payload RoomHistoryRequest request, Principal principal) {
        List<ChatMessage> messages = loadRoomHistoryUseCase.loadRecent(
            request.roomId(),
            request.resolvedLimit(historyDefaultLimit)
        );

        var payload = messages.stream().map(ChatMessageMapper::toPayload).toList();
        String user = principal != null && principal.getName() != null ? principal.getName() : "anonymous";
        messagingTemplate.convertAndSendToUser(user, "/queue/history", payload);
    }

    private String resolveSenderId(String senderIdFromRequest, Principal principal) {
        if (principal != null && principal.getName() != null && !principal.getName().isBlank()) {
            return principal.getName();
        }

        if (senderIdFromRequest == null || senderIdFromRequest.isBlank()) {
            return "anonymous";
        }

        return senderIdFromRequest;
    }
}
