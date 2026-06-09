package com.example.muggleflix.dto.user;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private String cardHolderName;
    private String cardLast4;
    private String cardExpiryMonth;
    private String cardExpiryYear;
    private Instant createdAt;
    private Instant updatedAt;
}
