//package com.videoapp.video_sharing_api;
//
//import com.azure.storage.blob.BlobServiceClient;
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//@SpringBootTest
//public class AzureBlobConnectionTest {
//    @Autowired
//    private BlobServiceClient blobServiceClient;
//
//    @Test
//    void shouldConnectToVideosContainer() {
//        boolean exists = blobServiceClient
//                .getBlobContainerClient("videos")
//                .exists();
//
//        assertTrue(exists, "The Azure videos container should exist");
//    }
//}

package com.videoapp.video_sharing_api;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;

@Disabled("Requires Azure credentials and a live Blob Storage account")
class AzureBlobConnectionTest {

    @Test
    void shouldConnectToVideosContainer() {
    }
}
