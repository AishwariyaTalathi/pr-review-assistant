package com.financeintel.api.account;

public record Account(
        Long id,
        String name,
        AccountType type
) {
}
