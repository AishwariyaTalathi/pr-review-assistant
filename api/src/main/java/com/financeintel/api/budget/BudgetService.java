package com.financeintel.api.budget;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BudgetService {

    private final BudgetRepository repository;

    public BudgetService(BudgetRepository repository) {
        this.repository = repository;
    }

    public BudgetStatus create(BudgetRequest request) {
        return repository.save(request);
    }

    public List<BudgetStatus> findAll() {
        return repository.findAll();
    }
}
