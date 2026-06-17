package com.banking.account.repository;

import com.banking.account.entity.Card;
import com.banking.account.entity.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {

    // 1
    Optional<Card> findByCardNumber(String cardNumber);
    // 2
    List<Card> findByAccountHolderId(Long holderId);
    // 3
    List<Card> findByStatus(CardStatus status);
    // 4 — expired cards
    @Query("SELECT c FROM Card c WHERE c.expiryDate < CURRENT_DATE")
    List<Card> findExpiredCards();

    boolean existsByCardNumber(String cardNumber);
}
