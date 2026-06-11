package com.example.muggleflix.service;

import com.example.muggleflix.dto.movie.MovieResponse;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface MovieService {

    MovieResponse createMovie(String movieName, MultipartFile movieFile);

    List<MovieResponse> getAllMovies(String movieName);

    MovieResponse getMovieById(Long id);

    MovieResponse updateMovie(Long id, String movieName, MultipartFile movieFile);

    void deleteMovie(Long id);
}
