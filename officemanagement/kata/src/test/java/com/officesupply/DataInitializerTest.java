package com.officesupply;

import com.officesupply.config.DataInitializer;
import com.officesupply.repositories.InventoryRepository;
import com.officesupply.repositories.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@DisplayName("DataInitializer Tests")
public class DataInitializerTest {

    @Mock private UserRepository userRepository;
    @Mock private InventoryRepository inventoryRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @Test
    @DisplayName("run: skips seeding when data already exists")
    void testRun_skipsWhenDataExists() throws Exception {
        MockitoAnnotations.openMocks(this);
        when(userRepository.count()).thenReturn(2L);
        when(inventoryRepository.count()).thenReturn(12L);

        DataInitializer initializer = new DataInitializer(userRepository, inventoryRepository, passwordEncoder);
        initializer.run();

        verify(userRepository, never()).save(any());
        verify(inventoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("run: seeds data when tables are empty")
    void testRun_seedsWhenEmpty() throws Exception {
        MockitoAnnotations.openMocks(this);
        when(userRepository.count()).thenReturn(0L);
        when(inventoryRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");

        DataInitializer initializer = new DataInitializer(userRepository, inventoryRepository, passwordEncoder);
        initializer.run();

        verify(userRepository, times(2)).save(any());
        verify(inventoryRepository, times(12)).save(any());
    }
}
