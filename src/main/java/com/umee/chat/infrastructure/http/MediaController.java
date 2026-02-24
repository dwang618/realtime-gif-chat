package com.umee.chat.infrastructure.http;

import com.umee.chat.infrastructure.http.dto.MediaUploadResponse;
import com.umee.chat.infrastructure.storage.LocalGifStorageService;
import java.util.concurrent.TimeUnit;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import java.util.List;

@RestController
@RequestMapping("/api/media")
public class MediaController {

    private final LocalGifStorageService localGifStorageService;

    public MediaController(LocalGifStorageService localGifStorageService) {
        this.localGifStorageService = localGifStorageService;
    }

    @GetMapping("/local-gifs")
    public List<String> listLocalGifs() {
        return localGifStorageService.listGifs();
    }

    @PostMapping(path = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MediaUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        String fileName = localGifStorageService.saveGif(file);
        String fileUrl = ServletUriComponentsBuilder
            .fromCurrentContextPath()
            .path("/api/media/files/")
            .path(fileName)
            .toUriString();

        return ResponseEntity.ok(new MediaUploadResponse(fileUrl, fileName, file.getSize()));
    }

    @GetMapping("/files/{fileName}")
    public ResponseEntity<Resource> fetchGif(@PathVariable String fileName) {
        Resource resource = localGifStorageService.loadGif(fileName);

        return ResponseEntity
            .ok()
            .cacheControl(CacheControl.maxAge(7, TimeUnit.DAYS).cachePublic())
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
            .contentType(MediaType.IMAGE_GIF)
            .body(resource);
    }
}