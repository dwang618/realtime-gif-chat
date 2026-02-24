package com.umee.chat.application.service;

import com.umee.chat.application.command.SendGifMessageCommand;
import com.umee.chat.application.port.inbound.LoadRoomHistoryUseCase;
import com.umee.chat.application.port.inbound.SendGifMessageUseCase;
import com.umee.chat.domain.model.ChatMessage;
import com.umee.chat.domain.port.ChatMessagePublisher;
import com.umee.chat.domain.port.ChatMessageStore;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Application service that handles chat messaging use-cases.
 *
 * Responsibilities:
 * - `sendGifMessage(...)`: Accepts a `SendGifMessageCommand`, constructs a
 *   `ChatMessage`, persists it via `ChatMessageStore`, and publishes it via
 *   `ChatMessagePublisher` to the room topic. Expected output: a persisted
 *   `ChatMessage` with generated `id` and `timestamp`.
 * - `loadRecent(...)`: Delegates to `ChatMessageStore.findRecentByRoom(...)`
 *   to return the most recent messages for a room. Expected output: a
 *   `List<ChatMessage>` limited by the `limit` parameter.
 */
@Service
public class ChatMessagingService implements SendGifMessageUseCase, LoadRoomHistoryUseCase {

    private static final Logger logger = LoggerFactory.getLogger(ChatMessagingService.class);

    private final ChatMessageStore chatMessageStore;
    private final ChatMessagePublisher chatMessagePublisher;
    private final Clock applicationClock;

    public ChatMessagingService(
        ChatMessageStore chatMessageStore,
        ChatMessagePublisher chatMessagePublisher,
        Clock applicationClock
    ) {
        this.chatMessageStore = chatMessageStore;
        this.chatMessagePublisher = chatMessagePublisher;
        this.applicationClock = applicationClock;
    }

    /**
     * Create, persist, and publish a GIF chat message.
     * Links to: `SendGifMessageCommand` (input), `ChatMessageStore` (persistence),
     * and `ChatMessagePublisher` (delivery to subscribers).
     *
     * Logs: input command summary and saved message id/timestamp.
     */
    @Override
    public ChatMessage sendGifMessage(SendGifMessageCommand command) {
        Objects.requireNonNull(command, "command must not be null");

        logger.info("sendGifMessage called: roomId={}, senderId={}, gifUrl={}",
            command.roomId(), command.senderId(), command.gifUrl());

        ChatMessage message = new ChatMessage(
            UUID.randomUUID().toString(),
            command.roomId(),
            command.senderId(),
            command.gifUrl(),
            command.caption(),
            Instant.now(applicationClock)
        );

        ChatMessage saved = chatMessageStore.save(message);
        chatMessagePublisher.publishToRoom(saved);
        return saved;
    }

    /**
     * Load recent messages for a room.
     * Links to: `ChatMessageStore.findRecentByRoom(roomId, limit)`.
     *
     * Logs: room and limit, and number of messages returned.
     */
    @Override
    public List<ChatMessage> loadRecent(String roomId, int limit) {
        logger.debug("loadRecent called: roomId={}, limit={}", roomId, limit);
        List<ChatMessage> results = chatMessageStore.findRecentByRoom(roomId, limit);
        logger.info("loadRecent returning {} messages for room={}", results.size(), roomId);
        return results;
    }
}
