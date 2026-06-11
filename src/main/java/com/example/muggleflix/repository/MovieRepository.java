package com.example.muggleflix.repository;

import com.example.muggleflix.entity.Movie;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findAllByOrderByCreatedAtDesc();

    List<Movie> findByMovieNameContainingIgnoreCaseOrderByCreatedAtDesc(String movieName);
}
