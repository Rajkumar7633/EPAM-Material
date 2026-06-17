package com.epam.edp.demo.repository.impl;

import com.epam.edp.demo.entity.TourEntity;
import com.epam.edp.demo.repository.TourRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.*;

class TourSeedInitializerTest {

    private static final String GARDEN_RESORT_ID = "123e4567-e89b-12d3-a456-426614174001";

    @Test
    void seedIfEmpty_mainToursAbsent_seedsSevenTours() {
        TourRepository repo = mock(TourRepository.class);
        when(repo.findById(GARDEN_RESORT_ID)).thenReturn(Optional.empty());
        List<TourEntity> captured = new ArrayList<>();
        when(repo.saveAll(anyIterable())).thenAnswer(inv -> {
            Iterable<TourEntity> arg = inv.getArgument(0);
            arg.forEach(captured::add);
            return captured;
        });

        new TourSeedInitializer(repo).seedIfEmpty();

        assertEquals(7, captured.size());
        assertTrue(captured.stream().anyMatch(t -> "Garden Resort & Spa".equals(t.getName())));
        assertTrue(captured.stream().anyMatch(t -> "HIKE".equals(t.getTourType())));
        for (TourEntity t : captured) {
            assertNotNull(t.getId());
            assertNotNull(t.getName());
            assertNotNull(t.getDestination());
            assertNotNull(t.getDurations());
            assertFalse(t.getDurations().isEmpty());
        }
    }

    @Test
    void seedIfEmpty_mainToursPresent_doesNotSeed() {
        TourRepository repo = mock(TourRepository.class);
        TourEntity existing = new TourEntity();
        existing.setId(GARDEN_RESORT_ID);
        when(repo.findById(GARDEN_RESORT_ID)).thenReturn(Optional.of(existing));

        new TourSeedInitializer(repo).seedIfEmpty();

        verify(repo, never()).saveAll(anyIterable());
        verify(repo, never()).save(any());
    }

    @Test
    void seedIfEmpty_mainToursAbsent_callsSaveAllOnce() {
        TourRepository repo = mock(TourRepository.class);
        when(repo.findById(GARDEN_RESORT_ID)).thenReturn(Optional.empty());
        when(repo.saveAll(anyIterable())).thenReturn(Collections.emptyList());

        new TourSeedInitializer(repo).seedIfEmpty();

        verify(repo, times(1)).saveAll(anyIterable());
    }
}
