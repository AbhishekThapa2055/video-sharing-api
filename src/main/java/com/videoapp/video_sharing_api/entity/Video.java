package com.videoapp.video_sharing_api.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;
@Entity

@Getter
@Setter
@NoArgsConstructor
@Table(name="videos")
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 150)
    private  String title;
    @Column(columnDefinition = "TEXT")
    private String description;
    @ManyToOne(fetch = FetchType.LAZY,optional = false)
    @JoinColumn(name="uploaded_by",nullable = false)
    private User uploaded_by;
    @Column(name = "blob_url", columnDefinition = "TEXT")
    private String blob_url;
    private OffsetDateTime created_at;
}

