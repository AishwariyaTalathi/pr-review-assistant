package com.financeintel.api.account;

import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Optional<Account> findById(Long id) {
        return repository.findById(id);
    }
}
