package com.indchat.media.service;

import com.indchat.media.exception.MediaServiceException;
import io.minio.*;
import io.minio.http.Method;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.UUID;
import java.util.Objects;

@Service
public class MediaService {

    private final MinioClient minioClient;

    @Value("${minio.bucket.name:indchat-media}")
    private String bucketName;

    public MediaService(MinioClient minioClient) {
        this.minioClient = minioClient;
    }

    @PostConstruct
    private void initializeBucket() {
        try {
            boolean bucketExists = minioClient.bucketExists(
                BucketExistsArgs.builder().bucket(bucketName).build()
            );

            if (!bucketExists) {
                minioClient.makeBucket(
                    MakeBucketArgs.builder().bucket(bucketName).build()
                );
            }
        } catch (Exception e) {
            throw new MediaServiceException("Failed to initialize MinIO bucket", e);
        }
    }

    public String uploadFile(MultipartFile file, UUID userId) {
        try {
            String fileName = generateFileName(file.getOriginalFilename(), userId);

            minioClient.putObject(
                PutObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileName)
                    .stream(file.getInputStream(), file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build()
            );

            return fileName;

        } catch (Exception e) {
            throw new MediaServiceException("Failed to upload file", e);
        }
    }

    public InputStream downloadFile(String fileName) {
        try {
            return minioClient.getObject(
                GetObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileName)
                    .build()
            );
        } catch (Exception e) {
            throw new MediaServiceException("Failed to download file", e);
        }
    }

    public String getPresignedUrl(String fileName) {
        try {
            return minioClient.getPresignedObjectUrl(
                GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET)
                    .bucket(bucketName)
                    .object(fileName)
                    .expiry(3600) // 1 hour in seconds
                    .build()
            );
        } catch (Exception e) {
            throw new MediaServiceException("Failed to generate presigned URL", e);
        }
    }

    public void deleteFile(String fileName) {
        try {
            minioClient.removeObject(
                RemoveObjectArgs.builder()
                    .bucket(bucketName)
                    .object(fileName)
                    .build()
            );
        } catch (Exception e) {
            throw new MediaServiceException("Failed to delete file", e);
        }
    }

    private String generateFileName(String originalFilename, UUID userId) {
        String extension = Objects.requireNonNull(originalFilename, "Original filename cannot be null")
                               .substring(originalFilename.lastIndexOf("."));
        return userId + "/" + UUID.randomUUID() + extension;
    }
}
