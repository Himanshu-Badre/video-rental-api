package com.rentvideo.controller;

import com.rentvideo.dto.response.RentalResponse;
import com.rentvideo.service.RentalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;

    /**
     * POST /api/books/{videoId}/return
     * Spec-required alias for returning a video
     */
    @PostMapping("/api/books/{videoId}/return")
    public ResponseEntity<RentalResponse> returnVideoAlias(@PathVariable Long videoId) {
        return ResponseEntity.ok(rentalService.returnVideo(videoId));
    }

    /**
     * GET /api/rentals/my
     * Private - Get current user's rental history (all)
     */
    @GetMapping("/api/rentals/my")
    public ResponseEntity<List<RentalResponse>> getMyRentals() {
        return ResponseEntity.ok(rentalService.getMyRentals());
    }

    /**
     * GET /api/rentals/my/active
     * Private - Get current user's active rentals
     */
    @GetMapping("/api/rentals/my/active")
    public ResponseEntity<List<RentalResponse>> getMyActiveRentals() {
        return ResponseEntity.ok(rentalService.getMyActiveRentals());
    }

    /**
     * GET /api/rentals
     * Private - ADMIN only: Get all rentals in the system
     */
    @GetMapping("/api/rentals")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RentalResponse>> getAllRentals() {
        return ResponseEntity.ok(rentalService.getAllRentals());
    }
}
