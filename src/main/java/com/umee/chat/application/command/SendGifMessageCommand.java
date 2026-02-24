package com.umee.chat.application.command;

public record SendGifMessageCommand(
    String roomId,
    String senderId,
    String gifUrl,
    String caption
) {
}
