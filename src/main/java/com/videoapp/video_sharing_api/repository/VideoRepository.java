package com.videoapp.video_sharing_api.repository;

import com.videoapp.video_sharing_api.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VideoRepository extends JpaRepository<Video,Long> {
}
