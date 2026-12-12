package com.finprio.service;

import com.finprio.dto.InfoDtos;
import com.finprio.dto.SavingGoalDtos;
import com.finprio.model.Category;
import com.finprio.model.Transaction;
import com.finprio.repository.TransactionRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class BudgetSuggestionsTest {

    private final SavingGoalService goalService = new SavingGoalService(null, null);

    private static InfoDtos.CategorySpendingSummary cat(String id, Integer priority, double avg, double budget) {
        InfoDtos.CategorySpendingSummary s = new InfoDtos.CategorySpendingSummary();
        s.setCategoryId(id);
        s.setTitle(id);
        s.setPriority(priority);
        s.setAverageMonthlySpent(avg);
        s.setBudget(budget);
        return s;
    }

    private static List<String> ids(List<SavingGoalDtos.BudgetCutSuggestion> out) {
        List<String> ids = new ArrayList<String>();
        for (SavingGoalDtos.BudgetCutSuggestion s : out) ids.add(s.getCategoryId());
        return ids;
    }

    @Test
    public void leastImportantCategoriesAreSuggestedFirstEvenWhenSmaller() {
        List<InfoDtos.CategorySpendingSummary> cats = Arrays.asList(
                cat("groceries", 1, 600, 700),   // most important, biggest spend, under budget
                cat("dining", 3, 300, 400),
                cat("shopping", 5, 150, 400));   // least important, smallest spend

        List<SavingGoalDtos.BudgetCutSuggestion> out = goalService.buildSuggestions(cats, 3000, 200, 12);

        assertEquals(Arrays.asList("shopping", "dining"), ids(out),
                "top-priority groceries is protected and the least important category comes first");
        // Least important gets the largest trim rate (35%), the middle tier 22.5%.
        assertEquals(52.5, out.get(0).getSuggestedMonthlyCut(), 0.001);
        assertEquals(67.5, out.get(1).getSuggestedMonthlyCut(), 0.001);
        assertEquals(Integer.valueOf(5), out.get(0).getPriority());
        assertTrue(out.get(0).getNudgeMessage().contains("lower priority"));
    }

    @Test
    public void topPriorityIsOnlySuggestedWhenOverItsOwnBudgetAndOnlyDownToIt() {
        List<InfoDtos.CategorySpendingSummary> cats = Arrays.asList(
                cat("groceries", 1, 800, 700),
                cat("shopping", 4, 200, 400));

        List<SavingGoalDtos.BudgetCutSuggestion> out = goalService.buildSuggestions(cats, 3000, 200, 12);

        assertEquals(Arrays.asList("shopping", "groceries"), ids(out), "protected categories come last");
        assertEquals(100.0, out.get(1).getSuggestedMonthlyCut(), 0.001, "only the overspend above the budget");
        assertTrue(out.get(1).getNudgeMessage().contains("top priorities"));
    }

    @Test
    public void unrankedSpendingIsTreatedAsLeastImportant() {
        List<InfoDtos.CategorySpendingSummary> cats = Arrays.asList(
                cat("groceries", 1, 500, 600),
                cat("dining", 2, 300, 400),
                cat("uncategorized", null, 100, 0));

        List<SavingGoalDtos.BudgetCutSuggestion> out = goalService.buildSuggestions(cats, 3000, 200, 12);

        assertEquals("uncategorized", out.get(0).getCategoryId());
        assertEquals(35.0, out.get(0).getSuggestedMonthlyCut(), 0.001);
    }

    @Test
    public void equalPrioritiesFallBackToOverspendThenSizeWithNothingProtected() {
        List<InfoDtos.CategorySpendingSummary> cats = Arrays.asList(
                cat("groceries", 1, 600, 700),
                cat("dining", 1, 300, 200),
                cat("shopping", 1, 100, 400));

        List<SavingGoalDtos.BudgetCutSuggestion> out = goalService.buildSuggestions(cats, 3000, 200, 12);

        assertEquals(Arrays.asList("dining", "groceries", "shopping"), ids(out));
        assertEquals(100.0, out.get(0).getSuggestedMonthlyCut(), 0.001, "overspend beats a 22.5% trim");
        assertTrue(out.get(1).getNudgeMessage().contains("Rank your categories"));
    }

    @Test
    public void monthsSavedReflectsTheCut() {
        List<InfoDtos.CategorySpendingSummary> cats = Collections.singletonList(cat("shopping", null, 400, 0));
        // 1200 remaining at 100/mo = 12 months; cut 140 -> 240/mo = 5 months.
        SavingGoalDtos.BudgetCutSuggestion s = goalService.buildSuggestions(cats, 1200, 100, 12).get(0);
        assertEquals(140.0, s.getSuggestedMonthlyCut(), 0.001);
        assertEquals(7, s.getMonthsSaved());
        assertTrue(s.getNudgeMessage().endsWith("for this goal. You'd reach this goal 7 months sooner."),
                s.getNudgeMessage());
    }

    // --- average monthly spending ---

    private static Transaction tx(String categoryId, double amount, LocalDate date) {
        Transaction t = new Transaction();
        if (categoryId != null) {
            Category c = new Category();
            c.setCategoryId(categoryId);
            c.setTitle(categoryId);
            c.setLabel(categoryId);
            t.setCategory(c);
        }
        t.setAmount(amount);
        t.setTransactionDate(date);
        return t;
    }

    private static InfoService infoWith(List<Transaction> txs) {
        TransactionRepository repo = mock(TransactionRepository.class);
        when(repo.findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(anyLong(), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(txs);
        return new InfoService(null, null, null, repo, null);
    }

    @Test
    public void averageIsSpreadOverTheHistoryNotJustThisMonth() {
        LocalDate today = LocalDate.of(2026, 12, 3); // early in the month
        // ~61 days of history: $1,000 in groceries plus a $50 refund that must be ignored.
        List<Transaction> txs = Arrays.asList(
                tx("groceries", 400, today.minusDays(60)),
                tx("groceries", 300, today.minusDays(30)),
                tx("groceries", 300, today.minusDays(1)),
                tx("groceries", -50, today.minusDays(2)));

        InfoService.SpendingAverages avg = infoWith(txs).computeAverageMonthlySpending(1L, today);

        assertEquals(61, avg.daysCovered);
        assertEquals(round2(1000 * (365.25 / 12) / 61), avg.total, 0.001);
        assertEquals(avg.total, avg.forCategory("groceries"), 0.001);
    }

    @Test
    public void shortHistoryIsNotScaledUpToAMonth() {
        LocalDate today = LocalDate.of(2026, 12, 3);
        InfoService.SpendingAverages avg = infoWith(Collections.singletonList(tx(null, 50, today)))
                .computeAverageMonthlySpending(1L, today);

        assertEquals(50.0, avg.total, 0.001);
        assertEquals(50.0, avg.forCategory("uncategorized"), 0.001);
    }

    @Test
    public void noHistoryMeansNoSpending() {
        InfoService.SpendingAverages avg = infoWith(Collections.<Transaction>emptyList())
                .computeAverageMonthlySpending(1L, LocalDate.of(2026, 12, 3));
        assertEquals(0.0, avg.total, 0.001);
        assertEquals(0, avg.daysCovered);
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
