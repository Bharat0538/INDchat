package com.indchat.media.controller;

import com.indchat.media.service.MediaService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/upload")
    public ResponseEntity<MediaUploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestHeader("X-User-Id") UUID userId) {

        String fileName = mediaService.uploadFile(file, userId);
        String presignedUrl = mediaService.getPresignedUrl(fileName);

        MediaUploadResponse response = new MediaUploadResponse(fileName, presignedUrl);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<InputStreamResource> downloadFile(@PathVariable String fileName) {
        InputStream fileStream = mediaService.downloadFile(fileName);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(new InputStreamResource(fileStream));
    }

    @GetMapping("/url/{fileName}")
    public ResponseEntity<String> getFileUrl(@PathVariable String fileName) {
        String presignedUrl = mediaService.getPresignedUrl(fileName);
        return ResponseEntity.ok(presignedUrl);
    }

    @DeleteMapping("/{fileName}")
    public ResponseEntity<Void> deleteFile(
            @PathVariable String fileName,
            @RequestHeader("X-User-Id") UUID userId) {
        mediaService.deleteFile(fileName);
        return ResponseEntity.ok().build();
    }

    public record MediaUploadResponse(String fileName, String url) {}
}
