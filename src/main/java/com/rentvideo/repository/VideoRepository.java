package com.rentvideo.repository;

import com.rentvideo.entity.Video;
import com.rentvideo.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {
    List<Video> findByAvailableTrue();

    List<Video> findByGenre(Genre genre);

    List<Video> findByTitleContainingIgnoreCase(String title);
}
