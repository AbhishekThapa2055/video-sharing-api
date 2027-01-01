
package com.videoapp.video_sharing_api.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.io.OutputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AzureBlobService {

    private final S3Client s3Client;

    @Value("${app.aws.s3.bucket}")
    private String bucketName;

    // Upload video to AWS S3
    public String uploadVideo(MultipartFile file) throws IOException {

        String originalFilename = file.getOriginalFilename();

        String safeFilename = originalFilename == null
                ? "video.mp4"
                : originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");

        String objectKey = "videos/" + UUID.randomUUID() + "-" + safeFilename;

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .contentType("video/mp4")
                .contentLength(file.getSize())
                .cacheControl("public, max-age=86400")
                .build();

        try (var inputStream = file.getInputStream()) {
            s3Client.putObject(
                    request,
                    RequestBody.fromInputStream(inputStream, file.getSize())
            );
        }

        // Store the S3 object key in PostgreSQL
        return objectKey;
    }

    // Get video size from S3
    public long getVideoSize(String objectKey) {

        HeadObjectRequest request = HeadObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        return s3Client.headObject(request).contentLength();
    }

    // Stream a specific byte range from S3
    public void streamVideoRange(
            String objectKey,
            long start,
            long length,
            OutputStream outputStream) {

        if (start < 0 || length <= 0) {
            throw new IllegalArgumentException("Invalid video byte range");
        }

        long end = Math.addExact(start, length - 1);

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .range("bytes=" + start + "-" + end)
                .build();

        try (ResponseInputStream<GetObjectResponse> inputStream =
                     s3Client.getObject(request)) {

            inputStream.transferTo(outputStream);

        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }
}
