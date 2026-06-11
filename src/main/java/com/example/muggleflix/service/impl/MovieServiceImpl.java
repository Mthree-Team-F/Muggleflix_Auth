package com.example.muggleflix.service.impl;

import com.example.muggleflix.dto.movie.MovieResponse;
import com.example.muggleflix.entity.Movie;
import com.example.muggleflix.exception.BadRequestException;
import com.example.muggleflix.exception.MovieNotFoundException;
import com.example.muggleflix.repository.MovieRepository;
import com.example.muggleflix.service.MovieStorageService;
import com.example.muggleflix.service.MovieService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final MovieStorageService movieStorageService;

    @Override
    public MovieResponse createMovie(String movieName, MultipartFile movieFile) {
        validateMovieInput(movieName, movieFile);
        String movieUrl = movieStorageService.upload(movieFile);

        Movie savedMovie = movieRepository.save(
                Movie.builder()
                        .movieName(movieName.trim())
                        .movieUrl(movieUrl)
                        .build()
        );

        log.info("Movie created successfully with id={} and name={}", savedMovie.getId(), savedMovie.getMovieName());
        return toResponse(savedMovie);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovieResponse> getAllMovies(String movieName) {
        List<Movie> movies = StringUtils.hasText(movieName)
                ? movieRepository.findByMovieNameContainingIgnoreCaseOrderByCreatedAtDesc(movieName.trim())
                : movieRepository.findAllByOrderByCreatedAtDesc();

        return movies.stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovieResponse getMovieById(Long id) {
        return toResponse(findMovieOrThrow(id));
    }

    @Override
    public MovieResponse updateMovie(Long id, String movieName, MultipartFile movieFile) {
        Movie movie = findMovieOrThrow(id);
        boolean hasMovieName = StringUtils.hasText(movieName);
        boolean hasMovieFile = movieFile != null && !movieFile.isEmpty();

        if (!hasMovieName && !hasMovieFile) {
            throw new BadRequestException("At least one field is required to update a movie");
        }

        if (hasMovieName) {
            movie.setMovieName(movieName.trim());
        }

        String previousMovieUrl = movie.getMovieUrl();
        if (hasMovieFile) {
            movie.setMovieUrl(movieStorageService.upload(movieFile));
        }

        Movie savedMovie = movieRepository.save(movie);
        if (hasMovieFile) {
            movieStorageService.deleteByUrl(previousMovieUrl);
        }
        log.info("Movie updated successfully with id={}", savedMovie.getId());
        return toResponse(savedMovie);
    }

    @Override
    public void deleteMovie(Long id) {
        Movie movie = findMovieOrThrow(id);
        movieStorageService.deleteByUrl(movie.getMovieUrl());
        movieRepository.delete(movie);
        log.info("Movie deleted successfully with id={}", id);
    }

    private Movie findMovieOrThrow(Long id) {
        return movieRepository.findById(id)
                .orElseThrow(() -> new MovieNotFoundException("Movie not found with id " + id));
    }

    private void validateMovieInput(String movieName, MultipartFile movieFile) {
        if (!StringUtils.hasText(movieName)) {
            throw new BadRequestException("Movie name is required");
        }
        if (movieFile == null || movieFile.isEmpty()) {
            throw new BadRequestException("Movie file is required");
        }
    }

    private MovieResponse toResponse(Movie movie) {
        return MovieResponse.builder()
                .id(movie.getId())
                .movieName(movie.getMovieName())
                .movieUrl(movie.getMovieUrl())
                .createdAt(movie.getCreatedAt())
                .updatedAt(movie.getUpdatedAt())
                .build();
    }
}
