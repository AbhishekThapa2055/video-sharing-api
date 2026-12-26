package com.videoapp.video_sharing_api.repository;

import com.videoapp.video_sharing_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;


public interface UserRepository extends JpaRepository<User,Long> {
}
