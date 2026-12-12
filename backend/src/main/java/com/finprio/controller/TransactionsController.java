package com.finprio.controller;

import com.finprio.dto.TransactionDtos;
import com.finprio.model.User;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.TransactionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/Transactions")
public class TransactionsController {

    private final TransactionService transactionService;

    public TransactionsController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping({"", "/"})
    @RequireAuth
    public ResponseEntity<TransactionDtos.PagedTransactionsResponse> search(
            @CurrentUser User user,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Double minAmount,
            @RequestParam(required = false) Double maxAmount,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "transactionDate") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        return ResponseEntity.ok(transactionService.search(
                user, q, categoryId, startDate, endDate, minAmount, maxAmount, page, size, sortBy, sortDir));
    }

    @PostMapping({"", "/"})
    @RequireAuth
    public ResponseEntity<TransactionDtos.TransactionResponse> create(
            @CurrentUser User user,
            @Valid @RequestBody TransactionDtos.CreateTransactionRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.create(user, req));
    }

    @PutMapping("/{id}")
    @RequireAuth
    public ResponseEntity<TransactionDtos.TransactionResponse> updateCategory(
            @CurrentUser User user,
            @PathVariable Long id,
            @RequestBody TransactionDtos.UpdateTransactionCategoryRequest req) {
        return ResponseEntity.ok(transactionService.updateCategory(user, id, req));
    }

    @DeleteMapping("/{id}")
    @RequireAuth
    public ResponseEntity<Map<String, String>> delete(@CurrentUser User user, @PathVariable Long id) {
        transactionService.delete(user, id);
        return ResponseEntity.ok(Collections.singletonMap("message", "Transaction removed."));
    }
}
