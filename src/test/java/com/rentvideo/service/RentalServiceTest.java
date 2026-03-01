package com.rentvideo.service;

import com.rentvideo.dto.response.RentalResponse;
import com.rentvideo.entity.*;
import com.rentvideo.exception.RentalLimitExceededException;
import com.rentvideo.exception.ResourceNotFoundException;
import com.rentvideo.exception.VideoNotAvailableException;
import com.rentvideo.repository.RentalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private VideoService videoService;

    @InjectMocks
    private RentalService rentalService;

    private User user;
    private Video video;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .email("customer@example.com")
                .password("encoded")
                .firstName("Jane")
                .lastName("Smith")
                .role(Role.CUSTOMER)
                .build();

        video = Video.builder()
                .id(1L)
                .title("The Matrix")
                .director("Wachowski Sisters")
                .genre(Genre.SCIENCE_FICTION)
                .available(true)
                .build();

        // Set up security context with the test user
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(user, null,
                user.getAuthorities());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    void rentVideo_ShouldReturnRentalResponse_WhenAllConditionsAreMet() {
        when(videoService.findVideoOrThrow(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndVideoAndActiveTrue(user, video)).thenReturn(Optional.empty());
        when(rentalRepository.countByUserAndActiveTrue(user)).thenReturn(0L);

        Rental savedRental = Rental.builder()
                .id(1L)
                .user(user)
                .video(video)
                .rentedAt(LocalDateTime.now())
                .active(true)
                .build();
        when(rentalRepository.save(any(Rental.class))).thenReturn(savedRental);

        RentalResponse response = rentalService.rentVideo(1L);

        assertThat(response).isNotNull();
        assertThat(response.getUserEmail()).isEqualTo("customer@example.com");
        assertThat(response.getVideoTitle()).isEqualTo("The Matrix");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void rentVideo_ShouldThrowVideoNotAvailableException_WhenVideoIsUnavailable() {
        video.setAvailable(false);
        when(videoService.findVideoOrThrow(1L)).thenReturn(video);

        assertThatThrownBy(() -> rentalService.rentVideo(1L))
                .isInstanceOf(VideoNotAvailableException.class)
                .hasMessageContaining("The Matrix");
    }

    @Test
    void rentVideo_ShouldThrowVideoNotAvailableException_WhenAlreadyRented() {
        Rental existingRental = Rental.builder()
                .id(99L).user(user).video(video).active(true)
                .rentedAt(LocalDateTime.now()).build();

        when(videoService.findVideoOrThrow(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndVideoAndActiveTrue(user, video))
                .thenReturn(Optional.of(existingRental));

        assertThatThrownBy(() -> rentalService.rentVideo(1L))
                .isInstanceOf(VideoNotAvailableException.class)
                .hasMessageContaining("already rented");
    }

    @Test
    void rentVideo_ShouldThrowRentalLimitExceededException_WhenUserHas2ActiveRentals() {
        when(videoService.findVideoOrThrow(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndVideoAndActiveTrue(user, video)).thenReturn(Optional.empty());
        when(rentalRepository.countByUserAndActiveTrue(user)).thenReturn(2L);

        assertThatThrownBy(() -> rentalService.rentVideo(1L))
                .isInstanceOf(RentalLimitExceededException.class)
                .hasMessageContaining("2");
    }

    @Test
    void returnVideo_ShouldMarkRentalAsInactive_WhenActiveRentalExists() {
        Rental activeRental = Rental.builder()
                .id(1L).user(user).video(video).active(true)
                .rentedAt(LocalDateTime.now()).build();

        Rental returnedRental = Rental.builder()
                .id(1L).user(user).video(video).active(false)
                .rentedAt(LocalDateTime.now()).returnedAt(LocalDateTime.now()).build();

        when(videoService.findVideoOrThrow(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndVideoAndActiveTrue(user, video))
                .thenReturn(Optional.of(activeRental));
        when(rentalRepository.save(any(Rental.class))).thenReturn(returnedRental);

        RentalResponse response = rentalService.returnVideo(1L);

        assertThat(response.isActive()).isFalse();
        assertThat(response.getReturnedAt()).isNotNull();
    }

    @Test
    void returnVideo_ShouldThrowResourceNotFoundException_WhenNoActiveRentalExists() {
        when(videoService.findVideoOrThrow(1L)).thenReturn(video);
        when(rentalRepository.findByUserAndVideoAndActiveTrue(user, video)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rentalService.returnVideo(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
