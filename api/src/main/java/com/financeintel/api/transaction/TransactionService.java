package com.financeintel.api.transaction;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository repository;

    public TransactionService(TransactionRepository repository) {
        this.repository = repository;
    }

    public Transaction create(TransactionRequest request) {
        return repository.save(request);
    }

    public Optional<Transaction> findById(Long id) {
        return repository.findById(id);
    }

    public List<Transaction> findAll(String category, Long accountId, LocalDate from, LocalDate to) {
        return repository.findAll().stream()
                .filter(t -> category == null || t.category().equals(category))
                .filter(t -> accountId == null || t.accountId().equals(accountId))
                .filter(t -> from == null || !t.date().isBefore(from))
                .filter(t -> to == null || !t.date().isAfter(to))
                .toList();
    }
}
