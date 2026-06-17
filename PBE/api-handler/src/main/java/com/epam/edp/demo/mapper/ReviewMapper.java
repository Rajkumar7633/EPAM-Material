package com.epam.edp.demo.mapper;

import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.tour.ReviewDTO;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {

    private final UserRepository userRepository;

    public ReviewMapper(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public ReviewDTO toDto(ReviewEntity entity) {
        ReviewDTO dto = new ReviewDTO();
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setRate(entity.getRate());
        dto.setReviewContent(entity.getReviewContent());

        // Resolve live from user record; fall back to stored snapshot
        if (entity.getAuthorUserId() != null) {
            userRepository.findById(entity.getAuthorUserId()).ifPresentOrElse(
                user -> {
                    dto.setAuthorName(user.fullName());
                    dto.setAuthorImageUrl(user.getPhotoUrl() != null
                            ? user.getPhotoUrl()
                            : entity.getAuthorImageUrl());
                },
                () -> {
                    dto.setAuthorName(entity.getAuthorName());
                    dto.setAuthorImageUrl(entity.getAuthorImageUrl());
                }
            );
        } else {
            dto.setAuthorName(entity.getAuthorName());
            dto.setAuthorImageUrl(entity.getAuthorImageUrl());
        }

        return dto;
    }
}
