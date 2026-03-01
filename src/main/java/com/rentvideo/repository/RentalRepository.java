package com.rentvideo.repository;

import com.rentvideo.entity.Rental;
import com.rentvideo.entity.User;
import com.rentvideo.entity.Video;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByUserAndActiveTrue(User user);

    List<Rental> findByUser(User user);

    Optional<Rental> findByUserAndVideoAndActiveTrue(User user, Video video);

    long countByUserAndActiveTrue(User user);
}
