package com.rentvideo.service;

import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.VideoResponse;
import com.rentvideo.entity.Genre;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.repository.VideoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    private Video video1;
    private Video video2;

    @BeforeEach
    void setUp() {
        video1 = Video.builder()
                .id(1L)
                .title("The Matrix")
                .director("Wachowski Sisters")
                .genre(Genre.SCIENCE_FICTION)
                .available(true)
                .build();

        video2 = Video.builder()
                .id(2L)
                .title("The Dark Knight")
                .director("Christopher Nolan")
                .genre(Genre.ACTION)
                .available(false)
                .build();
    }

    @Test
    void getAllVideos_ShouldReturnAllVideos() {
        when(videoRepository.findAll()).thenReturn(List.of(video1, video2));

        List<VideoResponse> result = videoService.getAllVideos();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getTitle()).isEqualTo("The Matrix");
        assertThat(result.get(1).getTitle()).isEqualTo("The Dark Knight");
    }

    @Test
    void getAvailableVideos_ShouldReturnOnlyAvailableVideos() {
        when(videoRepository.findByAvailableTrue()).thenReturn(List.of(video1));

        List<VideoResponse> result = videoService.getAvailableVideos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isAvailable()).isTrue();
        assertThat(result.get(0).getTitle()).isEqualTo("The Matrix");
    }

    @Test
    void getVideoById_ShouldReturnVideoResponse_WhenVideoExists() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));

        VideoResponse result = videoService.getVideoById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("The Matrix");
        assertThat(result.getGenre()).isEqualTo(Genre.SCIENCE_FICTION);
    }

    @Test
    void getVideoById_ShouldThrowResourceNotFoundException_WhenVideoDoesNotExist() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.getVideoById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void createVideo_ShouldSaveAndReturnVideoResponse() {
        VideoRequest request = new VideoRequest();
        request.setTitle("Inception");
        request.setDirector("Christopher Nolan");
        request.setGenre(Genre.SCIENCE_FICTION);
        request.setAvailable(true);

        Video savedVideo = Video.builder()
                .id(3L)
                .title("Inception")
                .director("Christopher Nolan")
                .genre(Genre.SCIENCE_FICTION)
                .available(true)
                .build();

        when(videoRepository.save(any(Video.class))).thenReturn(savedVideo);

        VideoResponse result = videoService.createVideo(request);

        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getTitle()).isEqualTo("Inception");
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    void updateVideo_ShouldUpdateAndReturnVideoResponse_WhenVideoExists() {
        VideoRequest request = new VideoRequest();
        request.setTitle("The Matrix Reloaded");
        request.setDirector("Wachowski Sisters");
        request.setGenre(Genre.SCIENCE_FICTION);
        request.setAvailable(true);

        Video updatedVideo = Video.builder()
                .id(1L)
                .title("The Matrix Reloaded")
                .director("Wachowski Sisters")
                .genre(Genre.SCIENCE_FICTION)
                .available(true)
                .build();

        when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));
        when(videoRepository.save(any(Video.class))).thenReturn(updatedVideo);

        VideoResponse result = videoService.updateVideo(1L, request);

        assertThat(result.getTitle()).isEqualTo("The Matrix Reloaded");
    }

    @Test
    void deleteVideo_ShouldDeleteVideo_WhenVideoExists() {
        when(videoRepository.findById(1L)).thenReturn(Optional.of(video1));

        assertThatCode(() -> videoService.deleteVideo(1L)).doesNotThrowAnyException();
        verify(videoRepository).delete(video1);
    }

    @Test
    void deleteVideo_ShouldThrowResourceNotFoundException_WhenVideoDoesNotExist() {
        when(videoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> videoService.deleteVideo(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void searchVideosByTitle_ShouldReturnMatchingVideos() {
        when(videoRepository.findByTitleContainingIgnoreCase("matrix")).thenReturn(List.of(video1));

        List<VideoResponse> result = videoService.searchVideosByTitle("matrix");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("The Matrix");
    }
}
