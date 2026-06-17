package com.epam.edp.demo.config;

import com.epam.edp.demo.domain.PrivilegeType;
import com.epam.edp.demo.domain.PrivilegedEmail;
import com.epam.edp.demo.repository.PrivilegedEmailRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrivilegedEmailSeedRunnerTest {

    @Mock
    private PrivilegedEmailRepository repo;

    @Test
    void run_savesNewEmail_skipsExistingAndBlank() throws Exception {
        PrivilegedEmailSeedRunner runner = new PrivilegedEmailSeedRunner(
                repo, List.of("new@example.com", "existing@example.com", "  "));

        when(repo.findByEmailIgnoreCaseAndPrivilegeType("new@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.empty());
        when(repo.findByEmailIgnoreCaseAndPrivilegeType("existing@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.of(new PrivilegedEmail("existing@example.com", PrivilegeType.TRAVEL_AGENT)));

        runner.run(null);

        ArgumentCaptor<PrivilegedEmail> captor = ArgumentCaptor.forClass(PrivilegedEmail.class);
        verify(repo, times(1)).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("new@example.com");
    }

    @Test
    void run_blankEmailsOnly_nothingSaved() throws Exception {
        PrivilegedEmailSeedRunner runner = new PrivilegedEmailSeedRunner(repo, List.of("  ", "\t", ""));

        runner.run(null);

        verify(repo, never()).save(any());
        verify(repo, never()).findByEmailIgnoreCaseAndPrivilegeType(any(), any());
    }

    @Test
    void run_allEmailsAlreadyPresent_nothingSaved() throws Exception {
        PrivilegedEmailSeedRunner runner = new PrivilegedEmailSeedRunner(
                repo, List.of("present@example.com"));

        when(repo.findByEmailIgnoreCaseAndPrivilegeType("present@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.of(new PrivilegedEmail("present@example.com", PrivilegeType.TRAVEL_AGENT)));

        runner.run(null);

        verify(repo, never()).save(any());
    }

    @Test
    void run_newEmail_trimmedBeforeLookup() throws Exception {
        PrivilegedEmailSeedRunner runner = new PrivilegedEmailSeedRunner(
                repo, List.of("  trimmed@example.com  "));

        when(repo.findByEmailIgnoreCaseAndPrivilegeType("trimmed@example.com", PrivilegeType.TRAVEL_AGENT))
                .thenReturn(Optional.empty());

        runner.run(null);

        verify(repo).findByEmailIgnoreCaseAndPrivilegeType("trimmed@example.com", PrivilegeType.TRAVEL_AGENT);
        verify(repo, times(1)).save(any());
    }
}
