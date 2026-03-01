package com.rentvideo.controller;

import com.rentvideo.dto.request.VideoRequest;
import com.rentvideo.dto.response.RentalResponse;
import com.rentvideo.dto.response.VideoResponse;
import com.rentvideo.entity.Genre;
import com.rentvideo.service.RentalService;
import com.rentvideo.service.VideoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/videos")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;
    private final RentalService rentalService;

    /**
     * GET /api/videos
     * Private - Any authenticated user can see all videos
     */
    @GetMapping
    public ResponseEntity<List<VideoResponse>> getAllVideos() {
        return ResponseEntity.ok(videoService.getAllVideos());
    }

    /**
     * GET /api/videos/available
     * Private - Any authenticated user can see available videos
     */
    @GetMapping("/available")
    public ResponseEntity<List<VideoResponse>> getAvailableVideos() {
        return ResponseEntity.ok(videoService.getAvailableVideos());
    }

    /**
     * GET /api/videos/{id}
     * Private - Any authenticated user can view video details
     */
    @GetMapping("/{id}")
    public ResponseEntity<VideoResponse> getVideoById(@PathVariable Long id) {
        return ResponseEntity.ok(videoService.getVideoById(id));
    }

    /**
     * GET /api/videos/genre/{genre}
     * Private - Filter videos by genre
     */
    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<VideoResponse>> getVideosByGenre(@PathVariable Genre genre) {
        return ResponseEntity.ok(videoService.getVideosByGenre(genre));
    }

    /**
     * GET /api/videos/search?title={title}
     * Private - Search videos by title
     */
    @GetMapping("/search")
    public ResponseEntity<List<VideoResponse>> searchVideosByTitle(@RequestParam String title) {
        return ResponseEntity.ok(videoService.searchVideosByTitle(title));
    }

    /**
     * POST /api/videos
     * Private - ADMIN only: Create a new video
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponse> createVideo(@Valid @RequestBody VideoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(videoService.createVideo(request));
    }

    /**
     * PUT /api/videos/{id}
     * Private - ADMIN only: Update video details
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VideoResponse> updateVideo(
            @PathVariable Long id,
            @Valid @RequestBody VideoRequest request) {
        return ResponseEntity.ok(videoService.updateVideo(id, request));
    }

    /**
     * DELETE /api/videos/{id}
     * Private - ADMIN only: Delete a video
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * POST /api/videos/{videoId}/rent
     * Private - CUSTOMER or ADMIN: Rent a video
     */
    @PostMapping("/{videoId}/rent")
    public ResponseEntity<RentalResponse> rentVideo(@PathVariable Long videoId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rentalService.rentVideo(videoId));
    }

    /**
     * POST /api/videos/{videoId}/return (as per spec: /api/books/{videoId}/return)
     * Private - CUSTOMER or ADMIN: Return a rented video
     */
    @PostMapping("/{videoId}/return")
    public ResponseEntity<RentalResponse> returnVideo(@PathVariable Long videoId) {
        return ResponseEntity.ok(rentalService.returnVideo(videoId));
    }
}
