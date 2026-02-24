package com.umee.chat.domain.model;

import java.net.URI;
import java.time.Instant;
import java.util.Objects;

public record ChatMessage(
    String id,
    String roomId,
    String senderId,
    String gifUrl,
    String caption,
    Instant sentAt
) {

    public ChatMessage {
        requireNotBlank(id, "id");
        requireNotBlank(roomId, "roomId");
        requireNotBlank(senderId, "senderId");
        requireNotBlank(gifUrl, "gifUrl");
        Objects.requireNonNull(sentAt, "sentAt must not be null");
        validateGifUrl(gifUrl);
        caption = caption == null ? "" : caption.strip();
    }

    private static void requireNotBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }

    private static void validateGifUrl(String gifUrl) {
        URI uri = URI.create(gifUrl);
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new IllegalArgumentException("gifUrl must be an absolute HTTP(S) URL");
        }
    }
}
