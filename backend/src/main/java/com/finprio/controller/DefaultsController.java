package com.finprio.controller;

import com.finprio.service.DefaultsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/Defaults")
public class DefaultsController {

    private final DefaultsService defaultsService;

    public DefaultsController(DefaultsService defaultsService) {
        this.defaultsService = defaultsService;
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Map<String, Object>>> getDefaultCategories() {
        return ResponseEntity.ok(defaultsService.getDefaultCategories());
    }

    @GetMapping("/fixed-expenses")
    public ResponseEntity<List<Map<String, Object>>> getDefaultFixedExpenses() {
        return ResponseEntity.ok(defaultsService.getDefaultFixedExpenses());
    }

    @GetMapping("/fixed-income")
    public ResponseEntity<List<Map<String, Object>>> getDefaultFixedIncome() {
        return ResponseEntity.ok(defaultsService.getDefaultFixedIncomes());
    }
}
