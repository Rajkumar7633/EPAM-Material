package com.epam.edp.demo.mapper;

import com.epam.edp.demo.domain.User;
import com.epam.edp.demo.dto.tour.ReviewDTO;
import com.epam.edp.demo.entity.ReviewEntity;
import com.epam.edp.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewMapperTest {

    @Mock
    private UserRepository userRepository;

    private ReviewMapper reviewMapper;

    @BeforeEach
    void setUp() {
        reviewMapper = new ReviewMapper(userRepository);
    }

    @Test
    void toDto_validEntity_mapsAllFields_fromStoredSnapshot() {
        // No authorUserId — falls back to stored fields
        ReviewEntity entity = new ReviewEntity();
        entity.setId("rev-1");
        entity.setTourId("tour-1");
        entity.setAuthorName("Alice");
        entity.setAuthorImageUrl("https://example.com/alice.jpg");
        entity.setCreatedAt("2024-06-01");
        entity.setRate(5);
        entity.setReviewContent("Excellent tour!");

        ReviewDTO dto = reviewMapper.toDto(entity);

        assertNotNull(dto);
        assertEquals("Alice", dto.getAuthorName());
        assertEquals("https://example.com/alice.jpg", dto.getAuthorImageUrl());
        assertEquals("2024-06-01", dto.getCreatedAt());
        assertEquals(5, dto.getRate());
        assertEquals("Excellent tour!", dto.getReviewContent());
    }

    @Test
    void toDto_withAuthorUserId_resolvesFromUser() {
        User user = new User("alice@example.com", "pw", "Alice", "Smith", com.epam.edp.demo.domain.Role.CUSTOMER);
        user.setPhotoUrl("https://example.com/alice.jpg");
        when(userRepository.findById("user-1")).thenReturn(Optional.of(user));

        ReviewEntity entity = new ReviewEntity();
        entity.setAuthorUserId("user-1");
        entity.setAuthorName("OldName"); // should be overridden
        entity.setAuthorImageUrl("https://old.jpg"); // should be overridden
        entity.setCreatedAt("2024-06-01");
        entity.setRate(4);
        entity.setReviewContent("Great!");

        ReviewDTO dto = reviewMapper.toDto(entity);

        assertEquals("Alice Smith", dto.getAuthorName());
        assertEquals("https://example.com/alice.jpg", dto.getAuthorImageUrl());
    }

    @Test
    void toDto_withAuthorUserId_userNotFound_fallsBackToSnapshot() {
        when(userRepository.findById("missing-user")).thenReturn(Optional.empty());

        ReviewEntity entity = new ReviewEntity();
        entity.setAuthorUserId("missing-user");
        entity.setAuthorName("Fallback Name");
        entity.setAuthorImageUrl("https://fallback.jpg");
        entity.setRate(3);

        ReviewDTO dto = reviewMapper.toDto(entity);

        assertEquals("Fallback Name", dto.getAuthorName());
        assertEquals("https://fallback.jpg", dto.getAuthorImageUrl());
    }

    @Test
    void toDto_nullFields_returnsDto() {
        ReviewEntity entity = new ReviewEntity();
        ReviewDTO dto = reviewMapper.toDto(entity);
        assertNotNull(dto);
        assertNull(dto.getAuthorName());
        assertEquals(0, dto.getRate());
    }
}
