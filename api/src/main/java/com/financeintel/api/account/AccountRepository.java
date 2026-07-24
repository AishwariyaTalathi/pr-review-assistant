package com.financeintel.api.account;

import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class AccountRepository {

    private final Map<Long, Account> store = new ConcurrentHashMap<>();

    public AccountRepository() {
        store.put(1L, new Account(1L, "Everyday Checking", AccountType.CHECKING));
        store.put(2L, new Account(2L, "Rewards Credit Card", AccountType.CREDIT_CARD));
    }

    public Optional<Account> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
}
