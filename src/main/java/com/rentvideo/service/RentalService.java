package com.rentvideo.service;

import com.rentvideo.dto.response.RentalResponse;
import com.rentvideo.entity.Rental;
import com.rentvideo.entity.User;
import com.rentvideo.entity.Video;
import com.rentvideo.exception.RentalLimitExceededException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.exception.VideoNotAvailableException;
import com.rentvideo.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RentalService {

    private static final int MAX_ACTIVE_RENTALS = 2;

    private final RentalRepository rentalRepository;
    private final VideoService videoService;

    @Transactional
    public RentalResponse rentVideo(Long videoId) {
        User currentUser = getCurrentUser();
        Video video = videoService.findVideoOrThrow(videoId);

        // Check if video is available
        if (!video.isAvailable()) {
            throw new VideoNotAvailableException("Video '" + video.getTitle() + "' is not available for rent");
        }

        // Check if user already has this video rented
        if (rentalRepository.findByUserAndVideoAndActiveTrue(currentUser, video).isPresent()) {
            throw new VideoNotAvailableException("You have already rented this video");
        }

        // Check rental limit
        long activeRentals = rentalRepository.countByUserAndActiveTrue(currentUser);
        if (activeRentals >= MAX_ACTIVE_RENTALS) {
            throw new RentalLimitExceededException(
                    "You have reached the maximum of " + MAX_ACTIVE_RENTALS
                            + " active rentals. Please return a video before renting another.");
        }

        Rental rental = Rental.builder()
                .user(currentUser)
                .video(video)
                .rentedAt(LocalDateTime.now())
                .active(true)
                .build();

        Rental savedRental = rentalRepository.save(rental);
        return mapToResponse(savedRental);
    }

    @Transactional
    public RentalResponse returnVideo(Long videoId) {
        User currentUser = getCurrentUser();
        Video video = videoService.findVideoOrThrow(videoId);

        Rental rental = rentalRepository.findByUserAndVideoAndActiveTrue(currentUser, video)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active rental found for video '" + video.getTitle() + "' by user '" + currentUser.getEmail()
                                + "'"));

        rental.setActive(false);
        rental.setReturnedAt(LocalDateTime.now());

        Rental updatedRental = rentalRepository.save(rental);
        return mapToResponse(updatedRental);
    }

    public List<RentalResponse> getMyRentals() {
        User currentUser = getCurrentUser();
        return rentalRepository.findByUser(currentUser).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<RentalResponse> getMyActiveRentals() {
        User currentUser = getCurrentUser();
        return rentalRepository.findByUserAndActiveTrue(currentUser).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<RentalResponse> getAllRentals() {
        return rentalRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (User) authentication.getPrincipal();
    }

    private RentalResponse mapToResponse(Rental rental) {
        return RentalResponse.builder()
                .id(rental.getId())
                .userId(rental.getUser().getId())
                .userEmail(rental.getUser().getEmail())
                .videoId(rental.getVideo().getId())
                .videoTitle(rental.getVideo().getTitle())
                .rentedAt(rental.getRentedAt())
                .returnedAt(rental.getReturnedAt())
                .active(rental.isActive())
                .build();
    }
}
