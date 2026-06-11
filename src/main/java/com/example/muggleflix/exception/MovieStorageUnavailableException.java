package com.example.muggleflix.exception;

public class MovieStorageUnavailableException extends RuntimeException {

    public MovieStorageUnavailableException(String message) {
        super(message);
    }
}
