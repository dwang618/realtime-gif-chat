package com.umee.chat.infrastructure.storage;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
/**
 * Local filesystem adapter for storing and serving GIF media used in demos
 * and local development.
 *
 * Responsibilities:
 * - `saveGif(MultipartFile)`: validates and stores a GIF, returning the stored filename.
 * - `loadGif(String)`: returns a `Resource` for the stored GIF.
 * - `listGifs()`: lists available GIF filenames in the storage folder.
 *
 * Future plan: implement a DB-backed or object-store-backed adapter (S3/MinIO,
 * or store metadata in Postgres) that exposes the same `LocalGifStorageService`
 * contract or a small interface so the application can switch storage
 * implementations without changing application logic.
 */
public class LocalGifStorageService {

    private static final Logger logger = LoggerFactory.getLogger(LocalGifStorageService.class);

    private static final Pattern SAFE_FILE_NAME = Pattern.compile("^[a-zA-Z0-9._-]+$");

    private final Path storageRoot;
    private final long maxGifSizeBytes;

    public LocalGifStorageService(
        @Value("${app.media.local-storage-path:var/chat-media}") String localStoragePath,
        @Value("${app.media.max-gif-size-bytes:10485760}") long maxGifSizeBytes
    ) {
        this.storageRoot = Paths.get(localStoragePath).toAbsolutePath().normalize();
        this.maxGifSizeBytes = maxGifSizeBytes;
    }

    public List<String> listGifs() {
        try {
            Files.createDirectories(storageRoot);
            try (Stream<Path> stream = Files.list(storageRoot)) {
                List<String> list = stream
                    .filter(p -> !Files.isDirectory(p))
                    .filter(p -> p.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".gif"))
                    .map(p -> p.getFileName().toString())
                    .collect(Collectors.toList());
                logger.debug("Found {} gif(s) in storage at {}", list.size(), storageRoot);
                return list;
            }
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to list GIFs", e);
        }
    }

    public String saveGif(MultipartFile file) {
        validateUpload(file);

        try {
            Files.createDirectories(storageRoot);

            String storedFileName = UUID.randomUUID() + ".gif";
            Path destination = storageRoot.resolve(storedFileName).normalize();

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
            }
            logger.info("Stored uploaded GIF originalName={} -> {} ({} bytes)", file.getOriginalFilename(), storedFileName, file.getSize());
            return storedFileName;
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store GIF file", exception);
        }
    }

    public Resource loadGif(String fileName) {
        validateStoredFileName(fileName);

        Path filePath = storageRoot.resolve(fileName).normalize();
        if (!filePath.startsWith(storageRoot)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file path");
        }

        if (!Files.exists(filePath)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "GIF file not found");
        }

        try {
            logger.debug("Loading GIF resource: {}", filePath);
            return new UrlResource(filePath.toUri());
        } catch (MalformedURLException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Invalid GIF resource", exception);
        }
    }

    private void validateUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file is required");
        }

        if (file.getSize() > maxGifSizeBytes) {
            throw new ResponseStatusException(
                HttpStatus.CONTENT_TOO_LARGE,
                "GIF size exceeds the allowed limit"
            );
        }

        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null || !originalFileName.toLowerCase(Locale.ROOT).endsWith(".gif")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only .gif files are allowed");
        }

        String contentType = file.getContentType();
        if (contentType != null && !"image/gif".equalsIgnoreCase(contentType)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image/gif files are allowed");
        }
    }

    private void validateStoredFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fileName is required");
        }

        if (!SAFE_FILE_NAME.matcher(fileName).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid fileName");
        }

        if (!fileName.toLowerCase(Locale.ROOT).endsWith(".gif")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only GIF files are supported");
        }
    }
}