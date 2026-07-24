package com.financeintel.api.budget;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/budgets")
public class BudgetController {

    private final BudgetService service;

    public BudgetController(BudgetService service) {
        this.service = service;
    }

    // POST /api/v1/budgets — set a monthly budget for a category, returns 201 with computed spend status
    @PostMapping
    public ResponseEntity<BudgetStatus> create(@RequestBody BudgetRequest request) {
        BudgetStatus created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // GET /api/v1/budgets — list all budgets with current spend vs. limit
    @GetMapping
    public List<BudgetStatus> list() {
        return service.findAll();
    }
}
