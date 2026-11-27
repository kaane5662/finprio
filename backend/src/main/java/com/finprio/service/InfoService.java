package com.finprio.service;

import com.finprio.dto.FinanceDtos;
import com.finprio.dto.InfoDtos;
import com.finprio.model.*;
import com.finprio.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class InfoService {

    private final FixedIncomeRepository fixedIncomeRepository;
    private final FixedExpenseRepository fixedExpenseRepository;
    private final UserCategoryRepository userCategoryRepository;
    private final TransactionRepository transactionRepository;
    private final SavingGoalRepository savingGoalRepository;

    public InfoService(FixedIncomeRepository fixedIncomeRepository,
                       FixedExpenseRepository fixedExpenseRepository,
                       UserCategoryRepository userCategoryRepository,
                       TransactionRepository transactionRepository,
                       SavingGoalRepository savingGoalRepository) {
        this.fixedIncomeRepository = fixedIncomeRepository;
        this.fixedExpenseRepository = fixedExpenseRepository;
        this.userCategoryRepository = userCategoryRepository;
        this.transactionRepository = transactionRepository;
        this.savingGoalRepository = savingGoalRepository;
    }

    public InfoDtos.OverviewResponse getOverview(User user) {
        double totalFixedIncome = sumMonthlyIncome(user.getId());
        double totalFixedExpenses = sumMonthlyFixedExpenses(user.getId());
        InfoDtos.CategoriesInfoResponse catInfo = getCategoriesInfo(user);

        double totalCategorySpending = catInfo.getTotalMonthlySpending();
        double totalCategoryBudget = 0.0;
        int overBudgetCount = 0;
        for (InfoDtos.CategorySpendingSummary summary : catInfo.getCategories()) {
            totalCategoryBudget += summary.getBudget();
            if (summary.isOverBudget()) {
                overBudgetCount++;
            }
        }

        double approximateSavings = round2(totalFixedIncome - totalFixedExpenses - totalCategorySpending);
        double savingsRate = totalFixedIncome > 0
                ? round2((approximateSavings / totalFixedIncome) * 100.0)
                : 0.0;

        InfoDtos.OverviewResponse dto = new InfoDtos.OverviewResponse();
        dto.setTotalFixedIncome(round2(totalFixedIncome));
        dto.setTotalFixedExpenses(round2(totalFixedExpenses));
        dto.setTotalCategorySpending(round2(totalCategorySpending));
        dto.setTotalCategoryBudget(round2(totalCategoryBudget));
        dto.setApproximateSavings(approximateSavings);
        dto.setMonthlyUserBudget(user.getBudget() != null ? round2(user.getBudget()) : 0.0);
        dto.setSavingsRatePercent(savingsRate);
        dto.setOverBudgetCount(overBudgetCount);

        if (overBudgetCount > 0) {
            dto.setNudgeBanner(String.format(
                    "Loss Alert: %d category budget%s exceeded this month. Reclaim overspend now before it delays your saving goals.",
                    overBudgetCount, overBudgetCount > 1 ? "s" : ""));
        } else if (approximateSavings > 0) {
            dto.setNudgeBanner(String.format(
                    "Shielded Surplus: You are protecting $%.2f/mo (%.1f%% of fixed income). Lock this into your top goal.",
                    approximateSavings, savingsRate));
        } else {
            dto.setNudgeBanner("Add your fixed income and category limits to start shielding monthly surplus.");
        }
        return dto;
    }

    public InfoDtos.CategoriesInfoResponse getCategoriesInfo(User user) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());

        List<Transaction> monthTx = transactionRepository
                .findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(user.getId(), start, end);
        List<UserCategory> userCategories = userCategoryRepository
                .findByUserIdOrderByPriorityAscCreatedAtDesc(user.getId());

        Map<String, Double> spendByCategoryId = new LinkedHashMap<String, Double>();
        Map<String, Category> categoryObjects = new LinkedHashMap<String, Category>();
        double totalMonthlySpending = 0.0;

        for (Transaction tx : monthTx) {
            if (tx.getAmount() == null || tx.getAmount() <= 0) continue;
            totalMonthlySpending += tx.getAmount();
            String catKey = tx.getCategory() != null ? tx.getCategory().getCategoryId() : "uncategorized";
            spendByCategoryId.put(catKey, round2(spendByCategoryId.getOrDefault(catKey, 0.0) + tx.getAmount()));
            if (tx.getCategory() != null) {
                categoryObjects.put(catKey, tx.getCategory());
            }
        }

        List<InfoDtos.CategorySpendingSummary> summaries = new ArrayList<InfoDtos.CategorySpendingSummary>();
        List<String> warnings = new ArrayList<String>();
        Set<String> seen = new HashSet<String>();

        for (UserCategory uc : userCategories) {
            String cid = uc.getCategory().getCategoryId();
            seen.add(cid);
            double spent = spendByCategoryId.getOrDefault(cid, 0.0);
            double budget = uc.getBudget() != null ? uc.getBudget() : 0.0;
            boolean over = budget > 0 && spent > budget;
            double remaining = round2(budget - spent);
            double pctUsed = budget > 0 ? round2((spent / budget) * 100.0) : (spent > 0 ? 100.0 : 0.0);

            InfoDtos.CategorySpendingSummary s = new InfoDtos.CategorySpendingSummary();
            s.setUserCategoryId(uc.getId());
            s.setCategoryId(cid);
            s.setLabel(uc.getCategory().getLabel());
            s.setTitle(uc.getCategory().getTitle());
            s.setColor(uc.getColor());
            s.setBudget(round2(budget));
            s.setSpent(round2(spent));
            s.setRemaining(remaining);
            s.setPercentUsed(pctUsed);
            s.setOverBudget(over);
            if (over) {
                double excess = round2(spent - budget);
                String warn = String.format("%s is $%.2f over its $%.2f safety limit.", uc.getCategory().getTitle(), excess, budget);
                s.setWarning(warn);
                warnings.add(warn);
            }
            summaries.add(s);
        }

        for (Map.Entry<String, Double> entry : spendByCategoryId.entrySet()) {
            if (seen.contains(entry.getKey())) continue;
            Category cat = categoryObjects.get(entry.getKey());
            InfoDtos.CategorySpendingSummary s = new InfoDtos.CategorySpendingSummary();
            s.setCategoryId(entry.getKey());
            s.setLabel(cat != null ? cat.getLabel() : "Unbudgeted");
            s.setTitle(cat != null ? cat.getTitle() : "Uncategorized");
            s.setColor("#64748B");
            s.setBudget(0.0);
            s.setSpent(round2(entry.getValue()));
            s.setRemaining(-round2(entry.getValue()));
            s.setPercentUsed(100.0);
            s.setOverBudget(true);
            String warn = String.format("%s has $%.2f in unbudgeted spending.", s.getTitle(), s.getSpent());
            s.setWarning(warn);
            warnings.add(warn);
            summaries.add(s);
        }

        List<FinanceDtos.FixedIncomeResponse> incomes = new ArrayList<FinanceDtos.FixedIncomeResponse>();
        for (FixedIncome fi : fixedIncomeRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(user.getId())) {
            incomes.add(FinanceDtos.FixedIncomeResponse.from(fi));
        }

        InfoDtos.CategoriesInfoResponse res = new InfoDtos.CategoriesInfoResponse();
        res.setMonth(YearMonth.now().toString());
        res.setCategories(summaries);
        res.setFixedIncomes(incomes);
        res.setOverBudgetWarnings(warnings);
        res.setTotalMonthlySpending(round2(totalMonthlySpending));
        return res;
    }

    public InfoDtos.CashFlowResponse getCashFlow(User user) {
        double income = sumMonthlyIncome(user.getId());
        double fixedExp = sumMonthlyFixedExpenses(user.getId());
        InfoDtos.CategoriesInfoResponse catInfo = getCategoriesInfo(user);
        double catSpend = catInfo.getTotalMonthlySpending();
        double netSavings = round2(income - fixedExp - catSpend);

        double goalTarget = 0.0;
        LocalDate now = LocalDate.now();
        for (SavingGoal g : savingGoalRepository.findByUserIdAndActiveTrueOrderByPriorityAscExpectedDateAsc(user.getId())) {
            double rem = Math.max(0.0, g.getAmount() - g.getCurrentAmount());
            long months = Math.max(1L, java.time.temporal.ChronoUnit.MONTHS.between(now.withDayOfMonth(1), g.getExpectedDate().withDayOfMonth(1)));
            goalTarget += rem / months;
        }

        double denom = income > 0 ? income : Math.max(1.0, fixedExp + catSpend);
        List<InfoDtos.CashFlowNode> nodes = new ArrayList<InfoDtos.CashFlowNode>();
        nodes.add(new InfoDtos.CashFlowNode("1. Inflow", "Fixed Income", round2(income), 100.0, "gold"));
        nodes.add(new InfoDtos.CashFlowNode("2. Commitments", "Fixed Expenses", round2(fixedExp), round2((fixedExp / denom) * 100.0), "slate"));
        for (InfoDtos.CategorySpendingSummary c : catInfo.getCategories()) {
            if (c.getSpent() > 0) {
                nodes.add(new InfoDtos.CashFlowNode(
                        "3. Category Spending",
                        c.getTitle(),
                        round2(c.getSpent()),
                        round2((c.getSpent() / denom) * 100.0),
                        c.isOverBudget() ? "danger" : "navy"
                ));
            }
        }
        nodes.add(new InfoDtos.CashFlowNode(
                "4. Category Savings",
                netSavings >= 0 ? "Protected Monthly Surplus" : "Monthly Deficit",
                round2(netSavings),
                round2((netSavings / denom) * 100.0),
                netSavings >= 0 ? "emerald" : "danger"
        ));

        InfoDtos.CashFlowResponse res = new InfoDtos.CashFlowResponse();
        res.setTotalFixedIncome(round2(income));
        res.setTotalFixedExpenses(round2(fixedExp));
        res.setTotalCategorySpending(round2(catSpend));
        res.setNetSavingsPool(round2(netSavings));
        res.setGoalAllocationTarget(round2(goalTarget));
        res.setFlow(nodes);
        return res;
    }

    public InfoDtos.SpendingTimeSeriesResponse getSpendingTimeSeries(User user) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now;
        List<Transaction> txs = transactionRepository
                .findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(user.getId(), start, end);

        Map<LocalDate, Double> daily = new TreeMap<LocalDate, Double>();
        LocalDate cursor = start;
        while (!cursor.isAfter(end)) {
            daily.put(cursor, 0.0);
            cursor = cursor.plusDays(1);
        }

        double total = 0.0;
        for (Transaction tx : txs) {
            if (tx.getAmount() != null && tx.getAmount() > 0) {
                LocalDate d = tx.getTransactionDate();
                daily.put(d, round2(daily.getOrDefault(d, 0.0) + tx.getAmount()));
                total += tx.getAmount();
            }
        }

        List<InfoDtos.SpendingPoint> points = new ArrayList<InfoDtos.SpendingPoint>();
        double cumulative = 0.0;
        for (Map.Entry<LocalDate, Double> e : daily.entrySet()) {
            cumulative = round2(cumulative + e.getValue());
            points.add(new InfoDtos.SpendingPoint(e.getKey().toString(), e.getValue(), cumulative));
        }

        double avg = points.isEmpty() ? 0.0 : round2(total / points.size());
        return new InfoDtos.SpendingTimeSeriesResponse(YearMonth.now().toString(), round2(total), avg, points);
    }

    public double sumMonthlyIncome(Long userId) {
        double sum = 0.0;
        for (FixedIncome fi : fixedIncomeRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)) {
            sum += fi.getMonthlyEquivalent();
        }
        return round2(sum);
    }

    public double sumMonthlyFixedExpenses(Long userId) {
        double sum = 0.0;
        for (FixedExpense fe : fixedExpenseRepository.findByUserIdAndActiveTrueOrderByCreatedAtDesc(userId)) {
            sum += fe.getMonthlyEquivalent();
        }
        return round2(sum);
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
