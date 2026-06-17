package com.banking.account.controller;

import com.banking.account.dto.CardDTO;
import com.banking.account.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @GetMapping
    public ResponseEntity<List<CardDTO>> getAll() {
        return ResponseEntity.ok(cardService.getAllCards());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CardDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.getCardById(id));
    }

    @GetMapping("/holder/{holderId}")
    public ResponseEntity<List<CardDTO>> getByHolder(@PathVariable Long holderId) {
        return ResponseEntity.ok(cardService.getCardsByHolder(holderId));
    }

    @PostMapping
    public ResponseEntity<CardDTO> create(@RequestBody CardDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.createCard(dto));
    }

    @PatchMapping("/{id}/block")
    public ResponseEntity<CardDTO> block(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.blockCard(id));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<CardDTO> activate(@PathVariable Long id) {
        return ResponseEntity.ok(cardService.activateCard(id));
    }
}
