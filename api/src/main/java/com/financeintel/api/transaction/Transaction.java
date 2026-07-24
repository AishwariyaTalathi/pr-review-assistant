package com.financeintel.api.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(
        Long id,
        Long accountId,
        BigDecimal amount,
        String merchant,
        String category,
        LocalDate date,
        String description
) {
}
