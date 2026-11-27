package com.finprio.service;

import com.finprio.dto.InfoDtos;
import com.finprio.dto.SavingGoalDtos;
import com.finprio.model.SavingGoal;
import com.finprio.model.User;
import com.finprio.repository.SavingGoalRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
public class SavingGoalService {

    private final SavingGoalRepository savingGoalRepository;
    private final InfoService infoService;

    public SavingGoalService(SavingGoalRepository savingGoalRepository, InfoService infoService) {
        this.savingGoalRepository = savingGoalRepository;
        this.infoService = infoService;
    }

    @Transactional
    public SavingGoalDtos.GoalResponse create(User user, SavingGoalDtos.SaveGoalRequest req) {
        SavingGoal goal = new SavingGoal();
        goal.setUser(user);
        goal.setTitle(req.getTitle().trim());
        goal.setDescription(req.getDescription());
        goal.setAmount(req.getAmount());
        goal.setCurrentAmount(req.getCurrentAmount() != null ? req.getCurrentAmount() : 0.0);
        goal.setExpectedDate(req.getExpectedDate());
        goal.setPriority(req.getPriority() != null ? req.getPriority() : 1);
        goal.setActive(req.getActive() != null ? req.getActive() : true);
        goal = savingGoalRepository.save(goal);
        return toSummaryResponse(user, goal);
    }

    public List<SavingGoalDtos.GoalResponse> getAll(User user) {
        List<SavingGoal> goals = savingGoalRepository.findByUserIdOrderByPriorityAscExpectedDateAsc(user.getId());
        List<SavingGoalDtos.GoalResponse> out = new ArrayList<SavingGoalDtos.GoalResponse>();
        for (SavingGoal g : goals) {
            out.add(toSummaryResponse(user, g));
        }
        return out;
    }

    public SavingGoalDtos.GoalResponse getOne(User user, Long goalId) {
        SavingGoal goal = savingGoalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saving goal not found"));
        return toSummaryResponse(user, goal);
    }

    @Transactional
    public SavingGoalDtos.GoalResponse update(User user, Long goalId, SavingGoalDtos.SaveGoalRequest req) {
        SavingGoal goal = savingGoalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saving goal not found"));
        if (req.getTitle() != null && !req.getTitle().trim().isEmpty()) goal.setTitle(req.getTitle().trim());
        if (req.getDescription() != null) goal.setDescription(req.getDescription());
        if (req.getAmount() != null) goal.setAmount(req.getAmount());
        if (req.getCurrentAmount() != null) goal.setCurrentAmount(req.getCurrentAmount());
        if (req.getExpectedDate() != null) goal.setExpectedDate(req.getExpectedDate());
        if (req.getPriority() != null) goal.setPriority(req.getPriority());
        if (req.getActive() != null) goal.setActive(req.getActive());
        goal = savingGoalRepository.save(goal);
        return toSummaryResponse(user, goal);
    }

    @Transactional
    public void delete(User user, Long goalId) {
        SavingGoal goal = savingGoalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saving goal not found"));
        savingGoalRepository.delete(goal);
    }

    public SavingGoalDtos.GoalOnTrackResponse getOnTrackProjection(User user, Long goalId) {
        SavingGoal goal = savingGoalRepository.findByIdAndUserId(goalId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Saving goal not found"));

        InfoDtos.OverviewResponse overview = infoService.getOverview(user);
        InfoDtos.CategoriesInfoResponse catInfo = infoService.getCategoriesInfo(user);

        double target = goal.getAmount();
        double current = goal.getCurrentAmount();
        double remaining = Math.max(0.0, round2(target - current));

        LocalDate today = LocalDate.now();
        long monthsRemaining = Math.max(1L, ChronoUnit.MONTHS.between(today.withDayOfMonth(1), goal.getExpectedDate().withDayOfMonth(1)));
        double requiredMonthly = round2(remaining / monthsRemaining);

        double monthlySurplus = Math.max(0.0, overview.getApproximateSavings());
        double estimatedMonthlySavings = monthlySurplus > 0 ? round2(monthlySurplus * 0.65) : 0.0;

        String status;
        LocalDate projectedDate;
        if (remaining <= 0.0) {
            status = "ACHIEVED";
            projectedDate = today;
        } else if (estimatedMonthlySavings <= 0.0) {
            status = "AT_RISK";
            projectedDate = goal.getExpectedDate().plusYears(2);
        } else {
            long monthsNeeded = (long) Math.ceil(remaining / estimatedMonthlySavings);
            projectedDate = today.plusMonths(monthsNeeded);
            if (estimatedMonthlySavings >= requiredMonthly * 1.15) {
                status = "AHEAD";
            } else if (estimatedMonthlySavings >= requiredMonthly * 0.95) {
                status = "ON_TRACK";
            } else {
                status = "AT_RISK";
            }
        }

        long daysVariance = ChronoUnit.DAYS.between(projectedDate, goal.getExpectedDate());
        double gap = round2(requiredMonthly - estimatedMonthlySavings);

        String riskNudge;
        if ("ACHIEVED".equals(status)) {
            riskNudge = "Goal secured! Lock this reserve in a protected vault so lifestyle creep cannot erode it.";
        } else if ("AHEAD".equals(status)) {
            riskNudge = String.format("Ahead of pace: your current $%.2f/mo savings pace reaches this goal ~%d days early. Automate transfers to lock in the win.",
                    estimatedMonthlySavings, Math.max(0L, daysVariance));
        } else if ("ON_TRACK".equals(status)) {
            riskNudge = String.format("On Track: sustaining $%.2f/mo keeps your %s deadline intact. Guard discretionary budgets to stay safe.",
                    estimatedMonthlySavings, goal.getExpectedDate());
        } else {
            riskNudge = String.format("At Risk: you are short by $%.2f/mo to hit %s. Redirecting overspend below prevents falling behind.",
                    Math.max(0.0, gap), goal.getExpectedDate());
        }

        int horizonMonths = (int) Math.min(24L, Math.max(6L, monthsRemaining + 2L));
        List<SavingGoalDtos.ProjectionPoint> trajectory = new ArrayList<SavingGoalDtos.ProjectionPoint>();
        YearMonth startYm = YearMonth.from(today);
        for (int i = 0; i <= horizonMonths; i++) {
            YearMonth ym = startYm.plusMonths(i);
            double expectedAtMonth = Math.min(target, round2(current + (requiredMonthly * i)));
            double projectedAtMonth = Math.min(target, round2(current + (estimatedMonthlySavings * i)));
            trajectory.add(new SavingGoalDtos.ProjectionPoint(ym.toString(), expectedAtMonth, projectedAtMonth, round2(target)));
        }

        List<SavingGoalDtos.BudgetCutSuggestion> suggestions = buildSuggestions(
                catInfo.getCategories(), remaining, estimatedMonthlySavings, monthsRemaining);

        SavingGoalDtos.GoalOnTrackResponse res = new SavingGoalDtos.GoalOnTrackResponse();
        res.setGoal(SavingGoalDtos.GoalResponse.from(goal, status, riskNudge, projectedDate));
        res.setStatus(status);
        res.setRemainingAmount(remaining);
        res.setMonthsRemaining(monthsRemaining);
        res.setRequiredMonthlySavings(requiredMonthly);
        res.setEstimatedMonthlySavings(estimatedMonthlySavings);
        res.setMonthlySurplusGap(gap);
        res.setProjectedCompletionDate(projectedDate);
        res.setDaysVariance(daysVariance);
        res.setRiskNudgeMessage(riskNudge);
        res.setTrajectory(trajectory);
        res.setSuggestions(suggestions);
        return res;
    }

    private List<SavingGoalDtos.BudgetCutSuggestion> buildSuggestions(
            List<InfoDtos.CategorySpendingSummary> categories,
            double remaining,
            double estimatedMonthlySavings,
            long currentMonthsTarget) {

        List<InfoDtos.CategorySpendingSummary> sorted = new ArrayList<InfoDtos.CategorySpendingSummary>(categories);
        Collections.sort(sorted, new Comparator<InfoDtos.CategorySpendingSummary>() {
            @Override
            public int compare(InfoDtos.CategorySpendingSummary a, InfoDtos.CategorySpendingSummary b) {
                if (a.isOverBudget() != b.isOverBudget()) {
                    return a.isOverBudget() ? -1 : 1;
                }
                return Double.compare(b.getSpent(), a.getSpent());
            }
        });

        List<SavingGoalDtos.BudgetCutSuggestion> out = new ArrayList<SavingGoalDtos.BudgetCutSuggestion>();
        for (InfoDtos.CategorySpendingSummary c : sorted) {
            if (c.getSpent() <= 20.0) continue;
            double suggestedCut = c.isOverBudget() && c.getBudget() > 0
                    ? round2(Math.max(25.0, c.getSpent() - c.getBudget()))
                    : round2(c.getSpent() * 0.20);

            int monthsSaved = 0;
            if (remaining > 0 && (estimatedMonthlySavings + suggestedCut) > 0) {
                long oldMonths = estimatedMonthlySavings > 0
                        ? (long) Math.ceil(remaining / estimatedMonthlySavings)
                        : currentMonthsTarget + 6;
                long newMonths = (long) Math.ceil(remaining / (estimatedMonthlySavings + suggestedCut));
                monthsSaved = (int) Math.max(0L, oldMonths - newMonths);
            }

            String nudge = c.isOverBudget()
                    ? String.format("Cap %s back to $%.2f/mo to stop leaking $%.2f/mo from your goal.", c.getTitle(), c.getBudget(), suggestedCut)
                    : String.format("Trim %s by 20%% ($%.2f/mo) to accelerate this goal by %d month%s.",
                    c.getTitle(), suggestedCut, monthsSaved, monthsSaved == 1 ? "" : "s");

            out.add(new SavingGoalDtos.BudgetCutSuggestion(
                    c.getCategoryId(),
                    c.getTitle(),
                    round2(c.getSpent()),
                    round2(c.getBudget()),
                    suggestedCut,
                    monthsSaved,
                    nudge
            ));
            if (out.size() >= 3) break;
        }
        return out;
    }

    private SavingGoalDtos.GoalResponse toSummaryResponse(User user, SavingGoal goal) {
        InfoDtos.OverviewResponse overview = infoService.getOverview(user);
        double remaining = Math.max(0.0, goal.getAmount() - goal.getCurrentAmount());
        LocalDate today = LocalDate.now();
        long monthsRemaining = Math.max(1L, ChronoUnit.MONTHS.between(today.withDayOfMonth(1), goal.getExpectedDate().withDayOfMonth(1)));
        double requiredMonthly = remaining / monthsRemaining;
        double estSavings = Math.max(0.0, overview.getApproximateSavings()) * 0.65;

        String status;
        LocalDate projected;
        String nudge;
        if (remaining <= 0.0) {
            status = "ACHIEVED";
            projected = today;
            nudge = "Target secured";
        } else if (estSavings <= 0.0) {
            status = "AT_RISK";
            projected = goal.getExpectedDate().plusYears(2);
            nudge = "At risk: boost monthly surplus to stay protected";
        } else {
            long needed = (long) Math.ceil(remaining / estSavings);
            projected = today.plusMonths(needed);
            if (estSavings >= requiredMonthly * 1.15) {
                status = "AHEAD";
                nudge = "Ahead of schedule — achievable earlier";
            } else if (estSavings >= requiredMonthly * 0.95) {
                status = "ON_TRACK";
                nudge = "On track for your target date";
            } else {
                status = "AT_RISK";
                nudge = String.format("Short $%.0f/mo — trim discretionary spend", requiredMonthly - estSavings);
            }
        }
        return SavingGoalDtos.GoalResponse.from(goal, status, nudge, projected);
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
