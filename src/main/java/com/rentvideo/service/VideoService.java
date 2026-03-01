package com.rentvideo.service;

import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.VideoResponse;
import com.rentvideo.entity.Genre;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.VideoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;

    public List<VideoResponse> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<VideoResponse> getAvailableVideos() {
        return videoRepository.findByAvailableTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public VideoResponse getVideoById(Long id) {
        Video video = findVideoOrThrow(id);
        return mapToResponse(video);
    }

    public List<VideoResponse> getVideosByGenre(Genre genre) {
        return videoRepository.findByGenre(genre).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<VideoResponse> searchVideosByTitle(String title) {
        return videoRepository.findByTitleContainingIgnoreCase(title).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public VideoResponse createVideo(VideoRequest request) {
        Video video = Video.builder()
                .title(request.getTitle())
                .director(request.getDirector())
                .genre(request.getGenre())
                .available(request.isAvailable())
                .build();
        return mapToResponse(videoRepository.save(video));
    }

    @Transactional
    public VideoResponse updateVideo(Long id, VideoRequest request) {
        Video video = findVideoOrThrow(id);
        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());
        video.setAvailable(request.isAvailable());
        return mapToResponse(videoRepository.save(video));
    }

    @Transactional
    public void deleteVideo(Long id) {
        Video video = findVideoOrThrow(id);
        videoRepository.delete(video);
    }

    public Video findVideoOrThrow(Long id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
    }

    public VideoResponse mapToResponse(Video video) {
        return VideoResponse.builder()
                .id(video.getId())
                .title(video.getTitle())
                .director(video.getDirector())
                .genre(video.getGenre())
                .available(video.isAvailable())
                .build();
    }
}
