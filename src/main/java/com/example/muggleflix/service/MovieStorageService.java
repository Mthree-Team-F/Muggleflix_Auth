package com.example.muggleflix.service;

import org.springframework.web.multipart.MultipartFile;

public interface MovieStorageService {

    String upload(MultipartFile movieFile);

    void deleteByUrl(String movieUrl);
}
