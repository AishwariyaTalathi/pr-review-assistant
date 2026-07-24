package com.financeintel.api.transaction;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TransactionRepository {

    private final Map<Long, Transaction> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);

    public Transaction save(TransactionRequest request) {
        long id = idSequence.incrementAndGet();
        Transaction transaction = new Transaction(
                id,
                request.accountId(),
                request.amount(),
                request.merchant(),
                request.category(),
                request.date(),
                request.description()
        );
        store.put(id, transaction);
        return transaction;
    }

    public Optional<Transaction> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<Transaction> findAll() {
        return List.copyOf(store.values());
    }
}
