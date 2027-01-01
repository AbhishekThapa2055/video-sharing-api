package com.videoapp.video_sharing_api.service;

import com.videoapp.video_sharing_api.dto.VideoResponse;
import com.videoapp.video_sharing_api.entity.User;
import com.videoapp.video_sharing_api.entity.Video;
import com.videoapp.video_sharing_api.mapper.VideoMapper;
import com.videoapp.video_sharing_api.repository.UserRepository;
import com.videoapp.video_sharing_api.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {
    private  final AzureBlobService azureBlobService;
    private final VideoRepository videoRepository;
    private  final UserRepository userRepository;
    private final SubtitleService subtitleService;
private  final VideoMapper videoMapper;
    public Video uploadVideo(String title, String description, Long userId, MultipartFile file) throws IOException
    {

        User user = userRepository.findById(userId)
            .orElseThrow(() ->
                    new IllegalArgumentException("User not found"));

        String blobUrl = azureBlobService.uploadVideo(file);

        Video video = new Video();
        video.setTitle(title);
        video.setDescription(description);
        video.setUploaded_by(user);
        video.setBlob_url(blobUrl);
        video.setCreated_at(OffsetDateTime.now());

//        return videoRepository.save(video);
        Video savedVideo = videoRepository.save(video);

// Start subtitle generation
        try {
            subtitleService.startTranscription(
                    savedVideo.getId(),
                    savedVideo.getBlob_url()
            );
        } catch (Exception e) {
            System.err.println("Failed to start subtitle generation: " + e.getMessage());
        }

        return savedVideo;
    }
    public List<VideoResponse> getAllVideos()
    {
        return videoRepository.findAll()
                .stream()
                .map(videoMapper::toResponse)
                .toList();
    }

    public Video getVideoById(Long id)
    {
        return videoRepository.findById(id).orElseThrow(()-> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Video not found"
        ));
    }
}
