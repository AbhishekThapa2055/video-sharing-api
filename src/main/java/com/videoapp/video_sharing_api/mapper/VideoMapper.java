package com.videoapp.video_sharing_api.mapper;

import com.videoapp.video_sharing_api.dto.VideoResponse;
import com.videoapp.video_sharing_api.entity.Video;
import org.springframework.stereotype.Component;

@Component
public class VideoMapper {
    public VideoResponse toResponse(Video video)
    {
        return new VideoResponse(
                video.getId(),
                video.getTitle(),
                video.getDescription(),
                "/api/videos/"+video.getId()+"/stream",
                video.getCreated_at()
        );

    }

}
