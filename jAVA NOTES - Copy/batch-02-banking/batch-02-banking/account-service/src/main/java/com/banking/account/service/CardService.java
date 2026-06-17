package com.banking.account.service;

import com.banking.account.dto.CardDTO;
import com.banking.account.entity.*;
import com.banking.account.exception.*;
import com.banking.account.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {

    private final CardRepository          cardRepository;
    private final AccountHolderRepository accountHolderRepository;
    private final AccountRepository       accountRepository;

    public List<CardDTO> getAllCards() {
        return cardRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public CardDTO getCardById(Long id) {
        return toDTO(findById(id));
    }

    public List<CardDTO> getCardsByHolder(Long holderId) {
        return cardRepository.findByAccountHolderId(holderId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CardDTO createCard(CardDTO dto) {
        if (cardRepository.existsByCardNumber(dto.getCardNumber()))
            throw new DuplicateResourceException("Card number already exists");

        AccountHolder holder = accountHolderRepository.findById(dto.getAccountHolderId())
                .orElseThrow(() -> new ResourceNotFoundException("AccountHolder", dto.getAccountHolderId()));

        Card card = Card.builder()
                .cardNumber(dto.getCardNumber())
                .cardType(dto.getCardType())
                .accountHolder(holder)
                .expiryDate(dto.getExpiryDate())
                .cvv(dto.getCvv())
                .dailyLimit(dto.getDailyLimit())
                .monthlyLimit(dto.getMonthlyLimit())
                .build();

        if (dto.getLinkedAccountId() != null) {
            AbstractAccount account = accountRepository.findById(dto.getLinkedAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account", dto.getLinkedAccountId()));
            card.setLinkedAccount(account);
        }

        return toDTO(cardRepository.save(card));
    }

    @Transactional
    public CardDTO blockCard(Long id) {
        Card card = findById(id);
        card.setStatus(CardStatus.BLOCKED);
        return toDTO(cardRepository.save(card));
    }

    @Transactional
    public CardDTO activateCard(Long id) {
        Card card = findById(id);
        card.setStatus(CardStatus.ACTIVE);
        return toDTO(cardRepository.save(card));
    }

    // ── Mapper ────────────────────────────────────────────────────────────

    private CardDTO toDTO(Card card) {
        return CardDTO.builder()
                .id(card.getId())
                .maskedCardNumber(card.getMaskedCardNumber())
                .cardType(card.getCardType())
                .status(card.getStatus())
                .expiryDate(card.getExpiryDate())
                .accountHolderId(card.getAccountHolder().getId())
                .linkedAccountId(card.getLinkedAccount() != null ? card.getLinkedAccount().getId() : null)
                .dailyLimit(card.getDailyLimit())
                .monthlyLimit(card.getMonthlyLimit())
                .createdAt(card.getCreatedAt())
                .build();
    }

    private Card findById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card", id));
    }
}
