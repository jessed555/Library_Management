package org.example.library_management.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
public class LoanResponseDTO {
    private long id;
    private long userId;
    private long bookId;
    private LocalDateTime borrowedAt;
    private LocalDateTime returnedAt;
    private boolean returned;
}
