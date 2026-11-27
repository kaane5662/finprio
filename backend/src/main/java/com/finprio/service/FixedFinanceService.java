package com.finprio.service;

import com.finprio.dto.FinanceDtos;
import com.finprio.model.FixedExpense;
import com.finprio.model.FixedIncome;
import com.finprio.model.User;
import com.finprio.repository.FixedExpenseRepository;
import com.finprio.repository.FixedIncomeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class FixedFinanceService {

    private final FixedIncomeRepository incomeRepository;
    private final FixedExpenseRepository expenseRepository;

    public FixedFinanceService(FixedIncomeRepository incomeRepository, FixedExpenseRepository expenseRepository) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
    }

    public List<FinanceDtos.FixedIncomeResponse> getIncomes(User user) {
        List<FixedIncome> list = incomeRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<FinanceDtos.FixedIncomeResponse> out = new ArrayList<FinanceDtos.FixedIncomeResponse>();
        for (FixedIncome fi : list) {
            out.add(FinanceDtos.FixedIncomeResponse.from(fi));
        }
        return out;
    }

    @Transactional
    public FinanceDtos.FixedIncomeResponse createIncome(User user, FinanceDtos.FixedIncomeRequest req) {
        FixedIncome fi = new FixedIncome();
        fi.setUser(user);
        fi.setIncomeId(req.getIncomeId());
        fi.setTitle(req.getTitle().trim());
        fi.setDescription(req.getDescription());
        fi.setAmount(req.getAmount());
        fi.setFrequency(req.getFrequency() != null ? req.getFrequency().toUpperCase() : "MONTHLY");
        fi.setActive(req.getActive() != null ? req.getActive() : true);
        return FinanceDtos.FixedIncomeResponse.from(incomeRepository.save(fi));
    }

    @Transactional
    public FinanceDtos.FixedIncomeResponse updateIncome(User user, Long id, FinanceDtos.FixedIncomeRequest req) {
        FixedIncome fi = incomeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fixed income not found"));
        if (req.getIncomeId() != null) fi.setIncomeId(req.getIncomeId());
        if (req.getTitle() != null && !req.getTitle().trim().isEmpty()) fi.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) fi.setDescription(req.getDescription());
        if (req.getAmount() != null) fi.setAmount(req.getAmount());
        if (req.getFrequency() != null) fi.setFrequency(req.getFrequency().toUpperCase());
        if (req.getActive() != null) fi.setActive(req.getActive());
        return FinanceDtos.FixedIncomeResponse.from(incomeRepository.save(fi));
    }

    @Transactional
    public void deleteIncome(User user, Long id) {
        FixedIncome fi = incomeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fixed income not found"));
        incomeRepository.delete(fi);
    }

    public List<FinanceDtos.FixedExpenseResponse> getExpenses(User user) {
        List<FixedExpense> list = expenseRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<FinanceDtos.FixedExpenseResponse> out = new ArrayList<FinanceDtos.FixedExpenseResponse>();
        for (FixedExpense fe : list) {
            out.add(FinanceDtos.FixedExpenseResponse.from(fe));
        }
        return out;
    }

    @Transactional
    public FinanceDtos.FixedExpenseResponse createExpense(User user, FinanceDtos.FixedExpenseRequest req) {
        FixedExpense fe = new FixedExpense();
        fe.setUser(user);
        fe.setExpenseId(req.getExpenseId());
        fe.setTitle(req.getTitle().trim());
        fe.setDescription(req.getDescription());
        fe.setAmount(req.getAmount());
        fe.setFrequency(req.getFrequency() != null ? req.getFrequency().toUpperCase() : "MONTHLY");
        fe.setDueDay(req.getDueDay() != null ? req.getDueDay() : 1);
        fe.setActive(req.getActive() != null ? req.getActive() : true);
        return FinanceDtos.FixedExpenseResponse.from(expenseRepository.save(fe));
    }

    @Transactional
    public FinanceDtos.FixedExpenseResponse updateExpense(User user, Long id, FinanceDtos.FixedExpenseRequest req) {
        FixedExpense fe = expenseRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fixed expense not found"));
        if (req.getExpenseId() != null) fe.setExpenseId(req.getExpenseId());
        if (req.getTitle() != null && !req.getTitle().trim().isEmpty()) fe.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) fe.setDescription(req.getDescription());
        if (req.getAmount() != null) fe.setAmount(req.getAmount());
        if (req.getFrequency() != null) fe.setFrequency(req.getFrequency().toUpperCase());
        if (req.getDueDay() != null) fe.setDueDay(req.getDueDay());
        if (req.getActive() != null) fe.setActive(req.getActive());
        return FinanceDtos.FixedExpenseResponse.from(expenseRepository.save(fe));
    }

    @Transactional
    public void deleteExpense(User user, Long id) {
        FixedExpense fe = expenseRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Fixed expense not found"));
        expenseRepository.delete(fe);
    }
}
