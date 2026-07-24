package com.financeintel.api.budget;

import java.math.BigDecimal;

public record BudgetStatus(
        Long id,
        String category,
        BigDecimal monthlyLimit,
        BigDecimal spentSoFar,
        double percentUsed
) {
}
