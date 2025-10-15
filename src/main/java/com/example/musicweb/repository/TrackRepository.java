
package com.example.musicweb.repository;

import com.example.musicweb.entity.Track;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface TrackRepository extends JpaRepository<Track, Long> {
    Page<Track> findByPublishedTrue(Pageable p);
}