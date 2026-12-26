package com.videoapp.video_sharing_api.config;

import com.azure.identity.DefaultAzureCredential;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AzureStorageConfig {
    @Bean
    public BlobServiceClient blobServiceClient()
    {
        return new BlobServiceClientBuilder()
                .endpoint("https://videostorageabc123.blob.core.windows.net/")
                .credential(new DefaultAzureCredentialBuilder().build())
                .buildClient();
    }

}
