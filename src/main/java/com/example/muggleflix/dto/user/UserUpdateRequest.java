package com.example.muggleflix.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {

    @Email
    @Size(max = 150)
    private String email;

    @Size(min = 8, max = 72)
    private String password;

    @Size(max = 120)
    private String cardHolderName;

    @Pattern(regexp = "^\\d{13,19}$", message = "Card number must contain 13 to 19 digits")
    private String cardNumber;

    @Pattern(regexp = "^(0[1-9]|1[0-2])$", message = "Card expiry month must be between 01 and 12")
    private String cardExpiryMonth;

    @Pattern(regexp = "^(\\d{2}|\\d{4})$", message = "Card expiry year must be 2 or 4 digits")
    private String cardExpiryYear;
}
