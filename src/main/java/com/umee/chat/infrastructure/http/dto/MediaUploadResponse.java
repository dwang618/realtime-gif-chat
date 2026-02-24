package com.umee.chat.infrastructure.http.dto;

public record MediaUploadResponse(
    String url,
    String fileName,
    long sizeBytes
) {
}