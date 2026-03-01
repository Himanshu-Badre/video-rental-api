package com.rentvideo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class VideoNotAvailableException extends RuntimeException {
    public VideoNotAvailableException(String message) {
        super(message);
    }
}
