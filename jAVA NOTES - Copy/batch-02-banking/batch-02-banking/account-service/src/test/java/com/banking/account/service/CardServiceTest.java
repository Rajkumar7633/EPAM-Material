package com.banking.account.service;

import com.banking.account.dto.CardDTO;
import com.banking.account.entity.*;
import com.banking.account.exception.DuplicateResourceException;
import com.banking.account.exception.ResourceNotFoundException;
import com.banking.account.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock CardRepository          cardRepository;
    @Mock AccountHolderRepository accountHolderRepository;
    @Mock AccountRepository       accountRepository;

    @InjectMocks CardService cardService;

    private AccountHolder holder;
    private Card card;

    @BeforeEach
    void setUp() {
        holder = AccountHolder.builder()
                .id(1L).firstName("Alice").lastName("Jones").email("alice@test.com").build();

        card = Card.builder()
                .id(1L)
                .cardNumber("4111111111111111")
                .cardType(CardType.DEBIT)
                .accountHolder(holder)
                .expiryDate(LocalDate.of(2028, 12, 31))
                .status(CardStatus.ACTIVE)
                .build();
    }

    @Test
    void createCard_success() {
        when(cardRepository.existsByCardNumber(any())).thenReturn(false);
        when(accountHolderRepository.findById(1L)).thenReturn(Optional.of(holder));
        when(cardRepository.save(any())).thenReturn(card);

        CardDTO dto = CardDTO.builder()
                .cardNumber("4111111111111111")
                .cardType(CardType.DEBIT)
                .accountHolderId(1L)
                .expiryDate(LocalDate.of(2028, 12, 31))
                .build();

        CardDTO result = cardService.createCard(dto);
        assertThat(result.getMaskedCardNumber()).endsWith("1111");
    }

    @Test
    void createCard_duplicateNumber_throws() {
        when(cardRepository.existsByCardNumber("4111111111111111")).thenReturn(true);
        CardDTO dto = CardDTO.builder()
                .cardNumber("4111111111111111").cardType(CardType.DEBIT).accountHolderId(1L).build();

        assertThatThrownBy(() -> cardService.createCard(dto))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void blockCard_setsStatusBlocked() {
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        CardDTO result = cardService.blockCard(1L);
        assertThat(card.getStatus()).isEqualTo(CardStatus.BLOCKED);
    }

    @Test
    void activateCard_setsStatusActive() {
        card.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(card));
        when(cardRepository.save(any())).thenReturn(card);

        cardService.activateCard(1L);
        assertThat(card.getStatus()).isEqualTo(CardStatus.ACTIVE);
    }

    @Test
    void getCardById_notFound_throws() {
        when(cardRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> cardService.getCardById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
