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
@RequestMapping("/FixedIncome")
@RequireAuth
public class FixedIncomeController {

    private final FixedFinanceService fixedFinanceService;

    public FixedIncomeController(FixedFinanceService fixedFinanceService) {
        this.fixedFinanceService = fixedFinanceService;
    }

    @GetMapping({"", "/"})
    public ResponseEntity<List<FinanceDtos.FixedIncomeResponse>> list(@CurrentUser User user) {
        return ResponseEntity.ok(fixedFinanceService.getIncomes(user));
    }

    @PostMapping({"", "/"})
    public ResponseEntity<FinanceDtos.FixedIncomeResponse> create(
            @CurrentUser User user,
            @Valid @RequestBody FinanceDtos.FixedIncomeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(fixedFinanceService.createIncome(user, req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FinanceDtos.FixedIncomeResponse> update(
            @CurrentUser User user,
            @PathVariable Long id,
            @RequestBody FinanceDtos.FixedIncomeRequest req) {
        return ResponseEntity.ok(fixedFinanceService.updateIncome(user, id, req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@CurrentUser User user, @PathVariable Long id) {
        fixedFinanceService.deleteIncome(user, id);
        return ResponseEntity.ok(Collections.singletonMap("message", "Fixed income deleted."));
    }
}
