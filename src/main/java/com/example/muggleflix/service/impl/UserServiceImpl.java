package com.example.muggleflix.service.impl;

import com.example.muggleflix.dto.auth.LoginRequest;
import com.example.muggleflix.dto.auth.RegisterRequest;
import com.example.muggleflix.dto.user.UserResponse;
import com.example.muggleflix.dto.user.UserUpdateRequest;
import com.example.muggleflix.entity.User;
import com.example.muggleflix.exception.BadRequestException;
import com.example.muggleflix.exception.DuplicateEmailException;
import com.example.muggleflix.exception.InvalidCredentialsException;
import com.example.muggleflix.exception.UserNotFoundException;
import com.example.muggleflix.mapper.UserMapper;
import com.example.muggleflix.repository.UserRepository;
import com.example.muggleflix.service.UserService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.getEmail());
        log.info("Register request received for email={}", email);

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Password and confirm password do not match");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException("A user already exists with email " + email);
        }

        User savedUser = userRepository.save(
                User.builder()
                        .email(email)
                        .passwordHash(passwordEncoder.encode(request.getPassword()))
                        .cardHolderName(request.getCardHolderName().trim())
                        .cardLast4(extractLast4(request.getCardNumber()))
                        .cardExpiryMonth(request.getCardExpiryMonth())
                        .cardExpiryYear(normalizeExpiryYear(request.getCardExpiryYear()))
                        .build()
        );

        log.info("User created successfully with id={} and email={}", savedUser.getId(), savedUser.getEmail());
        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public User login(LoginRequest request) {
        String email = normalizeEmail(request.getEmail());
        log.info("Login attempt for email={}", email);

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        log.info("Login successful for userId={} email={}", user.getId(), user.getEmail());
        return user;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userMapper.toResponses(userRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt")));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        return userMapper.toResponse(findUserOrThrow(id));
    }

    @Override
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        User user = findUserOrThrow(id);

        if (StringUtils.hasText(request.getEmail())) {
            String normalizedEmail = normalizeEmail(request.getEmail());
            if (!normalizedEmail.equalsIgnoreCase(user.getEmail())
                    && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new DuplicateEmailException("A user already exists with email " + normalizedEmail);
            }
            user.setEmail(normalizedEmail);
        }

        if (StringUtils.hasText(request.getPassword())) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        if (StringUtils.hasText(request.getCardHolderName())) {
            user.setCardHolderName(request.getCardHolderName().trim());
        }

        if (StringUtils.hasText(request.getCardNumber())) {
            user.setCardLast4(extractLast4(request.getCardNumber()));
        }

        if (StringUtils.hasText(request.getCardExpiryMonth())) {
            user.setCardExpiryMonth(request.getCardExpiryMonth());
        }

        if (StringUtils.hasText(request.getCardExpiryYear())) {
            user.setCardExpiryYear(normalizeExpiryYear(request.getCardExpiryYear()));
        }

        User savedUser = userRepository.save(user);
        log.info("User updated successfully with id={}", savedUser.getId());
        return userMapper.toResponse(savedUser);
    }

    @Override
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
        log.info("User deleted successfully with id={}", id);
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User not found with id " + id));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String extractLast4(String cardNumber) {
        if (!StringUtils.hasText(cardNumber) || cardNumber.length() < 4) {
            throw new BadRequestException("Card number must contain at least 4 digits");
        }
        return cardNumber.substring(cardNumber.length() - 4);
    }

    private String normalizeExpiryYear(String expiryYear) {
        String trimmedYear = expiryYear.trim();
        if (trimmedYear.length() == 2) {
            return "20" + trimmedYear;
        }
        if (trimmedYear.length() == 4) {
            return trimmedYear;
        }
        throw new BadRequestException("Card expiry year must be 2 or 4 digits");
    }
}
