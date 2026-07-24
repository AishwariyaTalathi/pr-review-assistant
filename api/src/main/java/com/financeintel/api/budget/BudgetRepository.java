package com.financeintel.api.budget;

import com.financeintel.api.transaction.TransactionRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BudgetRepository {

    private final Map<Long, BudgetRequest> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);
    private final TransactionRepository transactionRepository;

    public BudgetRepository(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public BudgetStatus save(BudgetRequest request) {
        long id = idSequence.incrementAndGet();
        store.put(id, request);
        return toStatus(id, request);
    }

    public List<BudgetStatus> findAll() {
        return store.entrySet().stream()
                .map(entry -> toStatus(entry.getKey(), entry.getValue()))
                .toList();
    }

    private BudgetStatus toStatus(Long id, BudgetRequest request) {
        YearMonth thisMonth = YearMonth.now();
        BigDecimal spentSoFar = transactionRepository.findAll().stream()
                .filter(t -> t.category().equals(request.category()))
                .filter(t -> YearMonth.from(t.date()).equals(thisMonth))
                .map(t -> t.amount())
                .reduce(BigDecimal.ZERO, (a, b) -> a.add(b));

        double percentUsed = request.monthlyLimit().compareTo(BigDecimal.ZERO) == 0
                ? 0.0
                : spentSoFar.divide(request.monthlyLimit(), 4, RoundingMode.HALF_UP).doubleValue() * 100;

        return new BudgetStatus(id, request.category(), request.monthlyLimit(), spentSoFar, percentUsed);
    }
}
