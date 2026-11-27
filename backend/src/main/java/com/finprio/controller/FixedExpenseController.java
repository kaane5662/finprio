package com.finprio.controller;

import com.finprio.dto.FinanceDtos;
import com.finprio.model.User;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.FixedFinanceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/FixedExpense")
@RequireAuth
public class FixedExpenseController {

    private final FixedFinanceService fixedFinanceService;

    public FixedExpenseController(FixedFinanceService fixedFinanceService) {
        this.fixedFinanceService = fixedFinanceService;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<FinanceDtos.FixedExpenseResponse>> list(@CurrentUser User user) {
        return ResponseEntity.ok(fixedFinanceService.getExpenses(user));
    }

    @PostMapping({"", "/"})
    public ResponseEntity<FinanceDtos.FixedExpenseResponse> create(
            @CurrentUser User user,
            @Valid @RequestBody FinanceDtos.FixedExpenseRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fixedFinanceService.createExpense(user, req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceDtos.FixedExpenseResponse> update(
            @CurrentUser User user,
            @PathVariable Long id,
            @RequestBody FinanceDtos.FixedExpenseRequest req) {
        return ResponseEntity.ok(fixedFinanceService.updateExpense(user, id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@CurrentUser User user, @PathVariable Long id) {
        fixedFinanceService.deleteExpense(user, id);
        return ResponseEntity.ok(Collections.singletonMap("message", "Fixed expense deleted."));
    }
}
