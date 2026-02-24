package com.umee.chat.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.umee.chat.application.command.SendGifMessageCommand;
import com.umee.chat.domain.model.ChatMessage;
import com.umee.chat.domain.port.ChatMessagePublisher;
import com.umee.chat.domain.port.ChatMessageStore;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChatMessagingServiceTest {

    private final CapturingStore store = new CapturingStore();
    private final CapturingPublisher publisher = new CapturingPublisher();
    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-02-23T00:00:00Z"), ZoneOffset.UTC);

    @Test
    void sendGifMessageStoresAndPublishesMessage() {
        ChatMessagingService service = new ChatMessagingService(store, publisher, fixedClock);

        ChatMessage message = service.sendGifMessage(
            new SendGifMessageCommand(
                "room-1",
                "alice",
                "https://example.com/sample.gif",
                "wave"
            )
        );

        assertThat(store.saved).hasSize(1);
        assertThat(publisher.published).hasSize(1);
        assertThat(message.roomId()).isEqualTo("room-1");
        assertThat(message.senderId()).isEqualTo("alice");
        assertThat(message.gifUrl()).isEqualTo("https://example.com/sample.gif");
        assertThat(message.sentAt()).isEqualTo(Instant.parse("2026-02-23T00:00:00Z"));
    }

    private static final class CapturingStore implements ChatMessageStore {

        private final List<ChatMessage> saved = new ArrayList<>();

        @Override
        public ChatMessage save(ChatMessage message) {
            saved.add(message);
            return message;
        }

        @Override
        public List<ChatMessage> findRecentByRoom(String roomId, int limit) {
            return saved.stream().filter(message -> message.roomId().equals(roomId)).limit(limit).toList();
        }
    }

    private static final class CapturingPublisher implements ChatMessagePublisher {

        private final List<ChatMessage> published = new ArrayList<>();

        @Override
        public void publishToRoom(ChatMessage message) {
            published.add(message);
        }
    }
}
