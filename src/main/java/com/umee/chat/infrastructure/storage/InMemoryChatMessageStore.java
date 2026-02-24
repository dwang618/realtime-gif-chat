package com.umee.chat.infrastructure.storage;

import com.umee.chat.domain.model.ChatMessage;
import com.umee.chat.domain.port.ChatMessageStore;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

/**
 * Lightweight in-memory message store used for development and tests.
 *
 * Responsibilities:
 * - `save(...)`: keep recent messages per room (bounded by MAX_MESSAGES_PER_ROOM)
 * - `findRecentByRoom(...)`: return recent messages in insertion order (newest first)
 *
 * Future plan: replace this adapter with a database-backed implementation
 * (e.g., Postgres collection or Redis list) exposing the same `ChatMessageStore`
 * interface so the application core remains unchanged.
 */
@Repository
public class InMemoryChatMessageStore implements ChatMessageStore {

    private static final Logger logger = LoggerFactory.getLogger(InMemoryChatMessageStore.class);
    private static final int MAX_MESSAGES_PER_ROOM = 200;

    private final Map<String, ConcurrentLinkedDeque<ChatMessage>> roomMessages = new ConcurrentHashMap<>();

    @Override
    public ChatMessage save(ChatMessage message) {
        ConcurrentLinkedDeque<ChatMessage> messages = roomMessages.computeIfAbsent(
            message.roomId(),
            key -> new ConcurrentLinkedDeque<>()
        );

        messages.addFirst(message);

        while (messages.size() > MAX_MESSAGES_PER_ROOM) {
            messages.pollLast();
        }

        logger.trace("Room {} now has {} messages (max={})", message.roomId(), messages.size(), MAX_MESSAGES_PER_ROOM);
        return message;
    }

    @Override
    public List<ChatMessage> findRecentByRoom(String roomId, int limit) {
        if (roomId == null || roomId.isBlank()) {
            throw new IllegalArgumentException("roomId must not be blank");
        }

        int safeLimit = Math.max(1, limit);
        logger.debug("Loading up to {} recent messages for room={}", safeLimit, roomId);

        ConcurrentLinkedDeque<ChatMessage> messages = roomMessages.get(roomId);
        if (messages == null) {
            logger.debug("No messages found for room={}", roomId);
            return List.of();
        }

        List<ChatMessage> results = messages.stream().limit(safeLimit).toList();
        logger.debug("Returning {} messages for room={}", results.size(), roomId);
        return results;
    }
}
