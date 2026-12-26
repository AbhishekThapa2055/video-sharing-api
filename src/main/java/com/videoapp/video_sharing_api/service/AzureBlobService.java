package com.videoapp.video_sharing_api.service;

import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobClientBuilder;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.models.BlobRange;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AzureBlobService {
    private  final BlobServiceClient blobServiceClient;
    //this code is for the upload the video in the azure
    public String uploadVideo(MultipartFile file) throws IOException
    {
        String blobName = UUID.randomUUID() + "-" + file.getOriginalFilename();
        BlobClient blobClient = blobServiceClient.getBlobContainerClient("videos").getBlobClient(blobName);

        try(InputStream inputStream = file.getInputStream())
        {
            blobClient.upload(inputStream,file.getSize(),true);
        }
        return blobClient.getBlobUrl();
    }


    // the method is for the downlaoad the azure store video

//    public void streamVideo(String blobUrl, OutputStream outputStream)
//    {
//        BlobClient blobClient = new BlobClientBuilder()
//                .endpoint(blobUrl)
//                .credential(new DefaultAzureCredentialBuilder().build())
//                .buildClient();
//
//        blobClient.downloadStream(outputStream);
//    }

//
//    public void streamVideo(String blobUrl, OutputStream outputStream) {
//
//        long start = System.nanoTime();
//
//        URI uri = URI.create(blobUrl);
//        String path = uri.getRawPath();
//        int containerEnd = path.indexOf('/', 1);
//
//        String containerName = path.substring(1, containerEnd);
//        String encodedBlobName = path.substring(containerEnd + 1);
//
//        String blobName = URLDecoder.decode(
//                encodedBlobName.replace("+", "%2B"),
//                StandardCharsets.UTF_8
//        );
//
//        BlobClient blobClient = blobServiceClient
//                .getBlobContainerClient(containerName)
//                .getBlobClient(blobName);
//
//        long clientReady = System.nanoTime();
//
//        System.out.println("Blob client setup: "
//                + (clientReady - start) / 1_000_000 + " ms");
//
//        try {
//            blobClient.downloadStream(outputStream);
//        } finally {
//            long finished = System.nanoTime();
//
//            System.out.println("Azure download/stream duration: "
//                    + (finished - clientReady) / 1_000_000 + " ms");
//
//            System.out.println("Total stream method duration: "
//                    + (finished - start) / 1_000_000 + " ms");
//        }
//    }

    public long getVideoSize(String blobUrl) {
        BlobClient blobClient = getBlobClient(blobUrl);
        return blobClient.getProperties().getBlobSize();
    }

    public void streamVideoRange(
            String blobUrl,
            long start,
            long length,
            OutputStream outputStream) {

        BlobClient blobClient = getBlobClient(blobUrl);

        try (var inputStream = blobClient.openInputStream(
                new BlobRange(start, length), null)) {

            inputStream.transferTo(outputStream);

        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private BlobClient getBlobClient(String blobUrl) {
        URI uri = URI.create(blobUrl);
        String path = uri.getRawPath();

        int containerEnd = path.indexOf('/', 1);
        if (containerEnd < 0) {
            throw new IllegalArgumentException("Invalid Azure blob URL");
        }

        String container = path.substring(1, containerEnd);
        String encodedName = path.substring(containerEnd + 1);

        String blobName = java.net.URLDecoder.decode(
                encodedName.replace("+", "%2B"),
                java.nio.charset.StandardCharsets.UTF_8);

        return blobServiceClient
                .getBlobContainerClient(container)
                .getBlobClient(blobName);
    }

}
