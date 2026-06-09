package com.example.muggleflix.mapper;

import com.example.muggleflix.dto.user.UserResponse;
import com.example.muggleflix.entity.User;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .cardHolderName(user.getCardHolderName())
                .cardLast4(user.getCardLast4())
                .cardExpiryMonth(user.getCardExpiryMonth())
                .cardExpiryYear(user.getCardExpiryYear())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    public List<UserResponse> toResponses(List<User> users) {
        return users.stream().map(this::toResponse).toList();
    }
}
