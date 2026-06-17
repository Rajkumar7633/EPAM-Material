package com.banking.account.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AccountHolderDTO {
    private Long id;
    @NotBlank @Size(max = 50) private String firstName;
    @NotBlank @Size(max = 50) private String lastName;
    @NotBlank @Email        private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String address;
    private String accountType;
    private List<AccountDTO> accounts;
    private List<CardDTO>    cards;
    private LocalDateTime    createdAt;
}
