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

    /** Share of the monthly surplus assumed to actually reach savings (a buffer for irregular spending). */
    static final double SAVINGS_CAPTURE_RATE = 0.65;
    static final double MIN_TRIM_RATE = 0.10;
    static final double MAX_TRIM_RATE = 0.35;
    static final double MIN_SPEND_TO_SUGGEST = 20.0;
    static final double MIN_CUT = 5.0;
    static final int MAX_SUGGESTIONS = 3;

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
        double estimatedMonthlySavings = monthlySurplus > 0 ? round2(monthlySurplus * SAVINGS_CAPTURE_RATE) : 0.0;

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

    /**
     * Suggests where to cut, guided by the user's category priorities (1 = most important).
     *
     * <ul>
     *   <li>Least important categories are suggested first; spending with no budget row of the
     *       user's counts as least important.</li>
     *   <li>The less important a category, the bigger the suggested trim: from
     *       {@link #MIN_TRIM_RATE} for the most important up to {@link #MAX_TRIM_RATE}.</li>
     *   <li>Categories in the user's most important tier are protected: they are only suggested
     *       when they run over the user's own budget, and then only back down to that budget.</li>
     *   <li>When every category has the same priority (the default), nothing is protected and
     *       categories are ranked by overspend, then by size.</li>
     * </ul>
     * Amounts are average monthly spending, so suggestions don't depend on the day of the month.
     */
    List<SavingGoalDtos.BudgetCutSuggestion> buildSuggestions(
            List<InfoDtos.CategorySpendingSummary> categories,
            double remaining,
            double estimatedMonthlySavings,
            long currentMonthsTarget) {

        Integer mostImportant = null;
        Integer leastImportant = null;
        for (InfoDtos.CategorySpendingSummary c : categories) {
            Integer p = c.getPriority();
            if (p == null) continue;
            if (mostImportant == null || p < mostImportant) mostImportant = p;
            if (leastImportant == null || p > leastImportant) leastImportant = p;
        }
        final boolean hasTiers = mostImportant != null && !mostImportant.equals(leastImportant);

        List<ScoredCategory> candidates = new ArrayList<ScoredCategory>();
        for (InfoDtos.CategorySpendingSummary c : categories) {
            double avg = c.getAverageMonthlySpent();
            if (avg <= MIN_SPEND_TO_SUGGEST) continue;

            double unimportance; // 0 = most important, 1 = least important
            if (c.getPriority() == null) {
                unimportance = 1.0;
            } else if (hasTiers) {
                unimportance = (double) (c.getPriority() - mostImportant) / (leastImportant - mostImportant);
            } else {
                unimportance = 0.5;
            }
            boolean isProtected = hasTiers && c.getPriority() != null && c.getPriority().equals(mostImportant);
            double overspend = c.getBudget() > 0 ? Math.max(0.0, avg - c.getBudget()) : 0.0;

            double cut;
            if (isProtected) {
                cut = overspend;
            } else {
                double trimRate = MIN_TRIM_RATE + (MAX_TRIM_RATE - MIN_TRIM_RATE) * unimportance;
                cut = Math.max(overspend, avg * trimRate);
            }
            cut = round2(cut);
            if (cut < MIN_CUT) continue;

            candidates.add(new ScoredCategory(c, unimportance, isProtected, overspend, cut));
        }

        Collections.sort(candidates, new Comparator<ScoredCategory>() {
            @Override
            public int compare(ScoredCategory a, ScoredCategory b) {
                if (a.isProtected != b.isProtected) return a.isProtected ? 1 : -1;
                int byImportance = Double.compare(b.unimportance, a.unimportance);
                if (byImportance != 0) return byImportance;
                boolean aUnranked = a.summary.getPriority() == null, bUnranked = b.summary.getPriority() == null;
                if (aUnranked != bUnranked) return aUnranked ? -1 : 1;
                boolean aOver = a.overspend > 0, bOver = b.overspend > 0;
                if (aOver != bOver) return aOver ? -1 : 1;
                return Double.compare(b.summary.getAverageMonthlySpent(), a.summary.getAverageMonthlySpent());
            }
        });

        List<SavingGoalDtos.BudgetCutSuggestion> out = new ArrayList<SavingGoalDtos.BudgetCutSuggestion>();
        for (ScoredCategory sc : candidates) {
            InfoDtos.CategorySpendingSummary c = sc.summary;
            double avg = round2(c.getAverageMonthlySpent());
            double suggestedCut = sc.cut;

            int monthsSaved = 0;
            if (remaining > 0) {
                long oldMonths = estimatedMonthlySavings > 0
                        ? (long) Math.ceil(remaining / estimatedMonthlySavings)
                        : currentMonthsTarget + 6;
                long newMonths = (long) Math.ceil(remaining / (estimatedMonthlySavings + suggestedCut));
                monthsSaved = (int) Math.max(0L, oldMonths - newMonths);
            }
            String sooner = monthsSaved > 0
                    ? String.format(" You'd reach this goal %d month%s sooner.", monthsSaved, monthsSaved == 1 ? "" : "s")
                    : "";

            String nudge;
            if (sc.isProtected) {
                nudge = String.format("%s is one of your top priorities, so we only suggest bringing it back to your "
                                + "$%.2f/mo budget (it averages $%.2f/mo). That frees $%.2f/mo.%s",
                        c.getTitle(), c.getBudget(), avg, suggestedCut, sooner);
            } else if (c.getPriority() == null) {
                nudge = String.format("%s averages $%.2f/mo with no budget or priority set. Trimming $%.2f/mo "
                                + "would free that money for this goal.%s",
                        c.getTitle(), avg, suggestedCut, sooner);
            } else if (sc.overspend > 0 && suggestedCut <= sc.overspend + 0.005) {
                nudge = String.format("Bring %s back to your $%.2f/mo budget (it averages $%.2f/mo) to free $%.2f/mo.%s",
                        c.getTitle(), c.getBudget(), avg, suggestedCut, sooner);
            } else if (hasTiers) {
                nudge = String.format("You ranked %s as a lower priority (#%d). Trimming it %d%% ($%.2f/mo of $%.2f/mo) "
                                + "frees money for this goal.%s",
                        c.getTitle(), c.getPriority(), Math.round(suggestedCut / avg * 100), suggestedCut, avg, sooner);
            } else {
                nudge = String.format("Trimming %s by %d%% ($%.2f/mo of $%.2f/mo) frees money for this goal.%s "
                                + "Rank your categories to get suggestions that protect what matters most to you.",
                        c.getTitle(), Math.round(suggestedCut / avg * 100), suggestedCut, avg, sooner);
            }

            out.add(new SavingGoalDtos.BudgetCutSuggestion(
                    c.getCategoryId(),
                    c.getTitle(),
                    avg,
                    round2(c.getBudget()),
                    suggestedCut,
                    monthsSaved,
                    nudge,
                    c.getPriority()
            ));
            if (out.size() >= MAX_SUGGESTIONS) break;
        }
        return out;
    }

    private static final class ScoredCategory {
        final InfoDtos.CategorySpendingSummary summary;
        final double unimportance;
        final boolean isProtected;
        final double overspend;
        final double cut;

        ScoredCategory(InfoDtos.CategorySpendingSummary summary, double unimportance,
                       boolean isProtected, double overspend, double cut) {
            this.summary = summary;
            this.unimportance = unimportance;
            this.isProtected = isProtected;
            this.overspend = overspend;
            this.cut = cut;
        }
    }

    private SavingGoalDtos.GoalResponse toSummaryResponse(User user, SavingGoal goal) {
        InfoDtos.OverviewResponse overview = infoService.getOverview(user);
        double remaining = Math.max(0.0, goal.getAmount() - goal.getCurrentAmount());
        LocalDate today = LocalDate.now();
        long monthsRemaining = Math.max(1L, ChronoUnit.MONTHS.between(today.withDayOfMonth(1), goal.getExpectedDate().withDayOfMonth(1)));
        double requiredMonthly = remaining / monthsRemaining;
        double estSavings = Math.max(0.0, overview.getApproximateSavings()) * SAVINGS_CAPTURE_RATE;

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
