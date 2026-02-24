package com.umee.chat.infrastructure.websocket.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SendGifMessageRequest(
    @NotBlank(message = "roomId is required")
    String roomId,

    String senderId,

    @NotBlank(message = "gifUrl is required")
    @Pattern(regexp = "^https?://.+", message = "gifUrl must be a valid HTTP(S) URL")
    String gifUrl,

    String caption
) {
}
