package com.umee.chat.infrastructure.storage;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LocalGifStorageServiceTest {

    @TempDir
    Path tempDirectory;

    @Test
    void saveGifStoresFileAndCanLoadIt() {
        LocalGifStorageService storageService = new LocalGifStorageService(tempDirectory.toString(), 1_024_000);

        MockMultipartFile gif = new MockMultipartFile(
            "file",
            "demo.gif",
            "image/gif",
            new byte[]{'G', 'I', 'F', '8', '9', 'a'}
        );

        String storedFileName = storageService.saveGif(gif);

        assertThat(storedFileName).endsWith(".gif");
        assertThat(storageService.loadGif(storedFileName).exists()).isTrue();
    }

    @Test
    void saveGifRejectsNonGifContentType() {
        LocalGifStorageService storageService = new LocalGifStorageService(tempDirectory.toString(), 1_024_000);

        MockMultipartFile png = new MockMultipartFile(
            "file",
            "demo.gif",
            "image/png",
            new byte[]{1, 2, 3}
        );

        assertThatThrownBy(() -> storageService.saveGif(png))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("Only image/gif files are allowed");
    }

    @Test
    void saveGifRejectsOversizedFiles() {
        LocalGifStorageService storageService = new LocalGifStorageService(tempDirectory.toString(), 4);

        MockMultipartFile gif = new MockMultipartFile(
            "file",
            "demo.gif",
            "image/gif",
            new byte[]{1, 2, 3, 4, 5}
        );

        assertThatThrownBy(() -> storageService.saveGif(gif))
            .isInstanceOf(ResponseStatusException.class)
            .hasMessageContaining("GIF size exceeds the allowed limit");
    }
}