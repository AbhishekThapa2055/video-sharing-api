//package com.videoapp.video_sharing_api.mapper;
//
//import com.videoapp.video_sharing_api.dto.VideoResponse;
//import com.videoapp.video_sharing_api.entity.Video;
//import org.springframework.stereotype.Component;
//
//@Component
//public class VideoMapper {
//    public VideoResponse toResponse(Video video)
//    {
//        return new VideoResponse(
//                video.getId(),
//                video.getTitle(),
//                video.getDescription(),
//                "/api/videos/"+video.getId()+"/stream",
//                video.getCreated_at()
//        );
//
//    }
//
//}

package com.videoapp.video_sharing_api.mapper;

import com.videoapp.video_sharing_api.dto.VideoResponse;
import com.videoapp.video_sharing_api.entity.Video;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class VideoMapper {

    @Value("${app.aws.cloudfront.domain}")
    private String cloudFrontDomain;

    public VideoResponse toResponse(Video video) {

        String objectKey = video.getBlob_url();

        String encodedKey = java.util.Arrays.stream(objectKey.split("/"))
                .map(segment -> URLEncoder.encode(
                        segment, StandardCharsets.UTF_8))
                .collect(java.util.stream.Collectors.joining("/"));

        String playbackUrl = "https://" + cloudFrontDomain
                + "/" + encodedKey;

        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                playbackUrl,
                video.getCreated_at()
        );
    }
}

