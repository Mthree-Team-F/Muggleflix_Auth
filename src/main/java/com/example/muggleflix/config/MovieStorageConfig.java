package com.example.muggleflix.config;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.example.muggleflix.exception.MovieStorageUnavailableException;
import com.example.muggleflix.service.MovieStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Configuration
public class MovieStorageConfig {

    @Bean
    @Primary
    @ConditionalOnProperty(name = "azure.storage.connection-string")
    public MovieStorageService azureMovieStorageService(
            @Value("${azure.storage.connection-string}") String connectionString,
            @Value("${azure.storage.container-name:test}") String containerName
    ) {
        if (!StringUtils.hasText(connectionString)) {
            throw new IllegalStateException("azure.storage.connection-string is required");
        }
        if (!StringUtils.hasText(containerName)) {
            throw new IllegalStateException("azure.storage.container-name is required");
        }

        BlobServiceClient blobServiceClient = new BlobServiceClientBuilder()
                .connectionString(connectionString)
                .buildClient();
        BlobContainerClient blobContainerClient = blobServiceClient.getBlobContainerClient(containerName);
        blobContainerClient.createIfNotExists();

        return new MovieStorageService() {
            @Override
            public String upload(MultipartFile movieFile) {
                String originalFilename = movieFile.getOriginalFilename();
                String safeFilename = StringUtils.hasText(originalFilename)
                        ? originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_")
                        : "movie";
                String blobName = "movies/" + UUID.randomUUID() + "-" + safeFilename;

                try {
                    BlobClient blobClient = blobContainerClient.getBlobClient(blobName);
                    try (InputStream inputStream = movieFile.getInputStream()) {
                        blobClient.upload(inputStream, movieFile.getSize(), true);
                    }
                    return blobClient.getBlobUrl();
                } catch (IOException ex) {
                    throw new UncheckedIOException("Failed to read movie file for upload", ex);
                }
            }

            @Override
            public void deleteByUrl(String movieUrl) {
                if (!StringUtils.hasText(movieUrl)) {
                    return;
                }

                String blobName = extractBlobName(movieUrl, blobContainerClient.getBlobContainerName());
                if (StringUtils.hasText(blobName)) {
                    blobContainerClient.getBlobClient(blobName).deleteIfExists();
                }
            }

            private String extractBlobName(String movieUrl, String containerName) {
                try {
                    URI uri = new URI(movieUrl);
                    String path = uri.getPath();
                    if (!StringUtils.hasText(path)) {
                        return null;
                    }

                    String containerPrefix = "/" + containerName + "/";
                    if (!path.startsWith(containerPrefix)) {
                        return null;
                    }

                    return path.substring(containerPrefix.length());
                } catch (URISyntaxException ex) {
                    return null;
                }
            }
        };
    }

    @Bean
    @ConditionalOnProperty(name = "azure.storage.connection-string", havingValue = "", matchIfMissing = true)
    public MovieStorageService noOpMovieStorageService() {
        return new MovieStorageService() {
            @Override
            public String upload(MultipartFile movieFile) {
                throw new MovieStorageUnavailableException("Azure Blob Storage is not configured");
            }

            @Override
            public void deleteByUrl(String movieUrl) {
                // no-op
            }
        };
    }
}
