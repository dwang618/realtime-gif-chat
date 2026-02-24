package com.umee.chat.infrastructure.websocket.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record RoomHistoryRequest(
    @NotBlank(message = "roomId is required")
    String roomId,

    @Min(value = 1, message = "limit must be at least 1")
    @Max(value = 100, message = "limit must be less than or equal to 100")
    Integer limit
) {

    public int resolvedLimit(int defaultLimit) {
        return limit == null ? defaultLimit : limit;
    }
}
