package com.example.muggleflix.dto.movie;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MovieResponse {

    private Long id;
    private String movieName;
    private String movieUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
