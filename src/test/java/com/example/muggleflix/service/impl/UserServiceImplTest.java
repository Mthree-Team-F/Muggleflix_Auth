package com.example.muggleflix.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.muggleflix.dto.auth.LoginRequest;
import com.example.muggleflix.dto.auth.RegisterRequest;
import com.example.muggleflix.dto.user.UserResponse;
import com.example.muggleflix.entity.User;
import com.example.muggleflix.exception.DuplicateEmailException;
import com.example.muggleflix.mapper.UserMapper;
import com.example.muggleflix.repository.UserRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private final UserMapper userMapper = new UserMapper();

    @Test
    void registerShouldPersistMaskedUserData() {
        RegisterRequest request = RegisterRequest.builder()
                .email("User@Example.com")
                .password("Password123!")
                .confirmPassword("Password123!")
                .cardHolderName("Harry Potter")
                .cardNumber("4111111111111111")
                .cardExpiryMonth("08")
                .cardExpiryYear("2028")
                .cvc("123")
                .build();

        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123!")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            user.setCreatedAt(Instant.parse("2026-01-01T00:00:00Z"));
            user.setUpdatedAt(Instant.parse("2026-01-01T00:00:00Z"));
            return user;
        });

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, userMapper);
        UserResponse response = service.register(request);

        assertThat(response.getEmail()).isEqualTo("user@example.com");
        assertThat(response.getCardLast4()).isEqualTo("1111");
        assertThat(response.getCardExpiryYear()).isEqualTo("2028");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void registerShouldRejectDuplicateEmail() {
        RegisterRequest request = RegisterRequest.builder()
                .email("user@example.com")
                .password("Password123!")
                .confirmPassword("Password123!")
                .cardHolderName("Harry Potter")
                .cardNumber("4111111111111111")
                .cardExpiryMonth("08")
                .cardExpiryYear("2028")
                .cvc("123")
                .build();

        when(userRepository.existsByEmailIgnoreCase("user@example.com")).thenReturn(true);

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, userMapper);
        assertThrows(DuplicateEmailException.class, () -> service.register(request));
    }

    @Test
    void loginShouldReturnUserWhenPasswordMatches() {
        LoginRequest request = LoginRequest.builder()
                .email("user@example.com")
                .password("Password123!")
                .build();

        User user = User.builder()
                .id(1L)
                .email("user@example.com")
                .passwordHash("hashed-password")
                .cardHolderName("Harry Potter")
                .cardLast4("1111")
                .cardExpiryMonth("08")
                .cardExpiryYear("2028")
                .createdAt(Instant.parse("2026-01-01T00:00:00Z"))
                .updatedAt(Instant.parse("2026-01-01T00:00:00Z"))
                .build();

        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123!", "hashed-password")).thenReturn(true);

        UserServiceImpl service = new UserServiceImpl(userRepository, passwordEncoder, userMapper);
        User response = service.login(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("user@example.com");
    }
}
