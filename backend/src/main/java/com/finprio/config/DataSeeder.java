package com.finprio.config;

import com.finprio.model.*;
import com.finprio.repository.*;
import com.finprio.service.DefaultsService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

@Component
public class DataSeeder implements CommandLineRunner {

    private final DefaultsService defaultsService;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final FixedIncomeRepository fixedIncomeRepository;
    private final FixedExpenseRepository fixedExpenseRepository;
    private final UserCategoryRepository userCategoryRepository;
    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final SavingGoalRepository savingGoalRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(DefaultsService defaultsService,
                      CategoryRepository categoryRepository,
                      UserRepository userRepository,
                      FixedIncomeRepository fixedIncomeRepository,
                      FixedExpenseRepository fixedExpenseRepository,
                      UserCategoryRepository userCategoryRepository,
                      BankAccountRepository bankAccountRepository,
                      TransactionRepository transactionRepository,
                      SavingGoalRepository savingGoalRepository,
                      PasswordEncoder passwordEncoder) {
        this.defaultsService = defaultsService;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.fixedIncomeRepository = fixedIncomeRepository;
        this.fixedExpenseRepository = fixedExpenseRepository;
        this.userCategoryRepository = userCategoryRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
        this.savingGoalRepository = savingGoalRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedDefaultCategories();
        seedDemoAccountIfMissing();
    }

    private void seedDefaultCategories() {
        for (Map<String, Object> item : defaultsService.getDefaultCategories()) {
            String categoryId = String.valueOf(item.get("category_id"));
            if (!categoryRepository.existsByCategoryId(categoryId)) {
                Category cat = new Category();
                cat.setCategoryId(categoryId);
                cat.setLabel(String.valueOf(item.get("label")));
                cat.setTitle(String.valueOf(item.get("title")));
                cat.setDescription(String.valueOf(item.get("description")));
                cat.setIsCustom(false);
                categoryRepository.save(cat);
            }
        }
    }

    private void seedDemoAccountIfMissing() {
        if (userRepository.existsByEmailIgnoreCase("demo@finprio.com")) {
            return;
        }

        User demo = new User();
        demo.setEmail("demo@finprio.com");
        demo.setPassword(passwordEncoder.encode("Demo1234!"));
        demo.setFullName("Jordan Vance");
        demo.setVerifiedAt(Instant.now());
        demo.setBudget(4200.0);
        demo.setCurrency("USD");
        demo.setRiskTolerance("CONSERVATIVE");
        demo.setNudgeFrequency("WEEKLY");
        demo = userRepository.save(demo);

        FixedIncome salary = new FixedIncome();
        salary.setUser(demo);
        salary.setIncomeId("primary_salary");
        salary.setTitle("Full-Time Salary (Net)");
        salary.setDescription("Bi-weekly technology product salary normalized monthly.");
        salary.setAmount(5600.0);
        salary.setFrequency("MONTHLY");
        salary.setActive(true);
        fixedIncomeRepository.save(salary);

        FixedIncome dividend = new FixedIncome();
        dividend.setUser(demo);
        dividend.setIncomeId("dividend_interest");
        dividend.setTitle("High-Yield Cash Reserve");
        dividend.setDescription("Automated treasury yield protecting emergency liquidity.");
        dividend.setAmount(220.0);
        dividend.setFrequency("MONTHLY");
        dividend.setActive(true);
        fixedIncomeRepository.save(dividend);

        FixedExpense rent = new FixedExpense();
        rent.setUser(demo);
        rent.setExpenseId("rent_mortgage");
        rent.setTitle("Rent / Mortgage");
        rent.setDescription("Primary apartment lease payment.");
        rent.setAmount(1650.0);
        rent.setFrequency("MONTHLY");
        rent.setDueDay(1);
        rent.setActive(true);
        fixedExpenseRepository.save(rent);

        FixedExpense insurance = new FixedExpense();
        insurance.setUser(demo);
        insurance.setExpenseId("health_auto_insurance");
        insurance.setTitle("Health & Auto Insurance");
        insurance.setDescription("Downside risk protection coverage.");
        insurance.setAmount(240.0);
        insurance.setFrequency("MONTHLY");
        insurance.setDueDay(15);
        insurance.setActive(true);
        fixedExpenseRepository.save(insurance);

        FixedExpense internet = new FixedExpense();
        internet.setUser(demo);
        internet.setExpenseId("internet_mobile");
        internet.setTitle("Internet & Mobile Plan");
        internet.setDescription("Fiber internet and wireless line.");
        internet.setAmount(110.0);
        internet.setFrequency("MONTHLY");
        internet.setDueDay(18);
        internet.setActive(true);
        fixedExpenseRepository.save(internet);

        BankAccount checking = new BankAccount();
        checking.setUser(demo);
        checking.setAccessToken("access-sandbox-demo-finprio");
        checking.setProvider("plaid");
        checking.setItemId("item-demo-001");
        checking.setAccountId("acct-demo-checking");
        checking.setInstitutionName("First Republic Vault");
        checking.setAccountName("Premier Checking");
        checking.setAccountMask("4821");
        checking.setAccountType("depository");
        checking.setAccountSubtype("checking");
        checking.setCurrentBalance(8420.50);
        checking.setAvailableBalance(8210.00);
        checking.setLastSyncedAt(Instant.now());
        checking = bankAccountRepository.save(checking);

        UserCategory groceriesUc = attachUserCategory(demo, "groceries", 550.0, 12.0, 1, "#D4AF37");
        UserCategory diningUc = attachUserCategory(demo, "dining_out", 320.0, 7.0, 2, "#E11D48");
        UserCategory transportUc = attachUserCategory(demo, "transportation", 260.0, 5.5, 3, "#38BDF8");
        UserCategory entertainmentUc = attachUserCategory(demo, "entertainment", 180.0, 4.0, 4, "#818CF8");
        UserCategory shoppingUc = attachUserCategory(demo, "shopping", 250.0, 5.0, 5, "#F59E0B");
        UserCategory healthcareUc = attachUserCategory(demo, "healthcare", 150.0, 3.0, 6, "#10B981");

        LocalDate today = LocalDate.now();
        int monthLen = today.getDayOfMonth();
        seedTx(demo, checking, groceriesUc, 132.45, "Whole Foods Market", "Weekly groceries & produce", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 2))));
        seedTx(demo, checking, groceriesUc, 118.20, "Trader Joe's", "Pantry restock", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 9))));
        seedTx(demo, checking, groceriesUc, 146.80, "Whole Foods Market", "Fresh groceries", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 16))));
        seedTx(demo, checking, diningUc, 64.50, "Sweetgreen & Blue Bottle", "Workday lunches & coffee", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 4))));
        seedTx(demo, checking, diningUc, 148.00, "Osteria Mozza", "Weekend dinner out", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 11))));
        seedTx(demo, checking, diningUc, 152.90, "Uber Eats", "Late-night takeout surge", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 18))));
        seedTx(demo, checking, transportUc, 58.40, "Shell Station", "Fuel refill", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 6))));
        seedTx(demo, checking, transportUc, 74.00, "Metro Transit Pass", "Monthly commuter pass", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 12))));
        seedTx(demo, checking, entertainmentUc, 49.99, "AMC Theatres & Spotify", "Weekend movie + streaming", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 14))));
        seedTx(demo, checking, shoppingUc, 294.00, "Nordstrom Rack", "Seasonal apparel", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 15))));
        seedTx(demo, checking, healthcareUc, 42.00, "CVS Pharmacy", "Prescriptions & wellness", today.withDayOfMonth(Math.max(1, Math.min(monthLen, 19))));

        SavingGoal emergencyGoal = new SavingGoal();
        emergencyGoal.setUser(demo);
        emergencyGoal.setTitle("6-Month Emergency Fortress");
        emergencyGoal.setDescription("Shield household stability against unexpected income shocks.");
        emergencyGoal.setAmount(15000.0);
        emergencyGoal.setCurrentAmount(9600.0);
        emergencyGoal.setExpectedDate(today.plusMonths(4));
        emergencyGoal.setPriority(1);
        emergencyGoal.setActive(true);
        savingGoalRepository.save(emergencyGoal);

        SavingGoal houseGoal = new SavingGoal();
        houseGoal.setUser(demo);
        houseGoal.setTitle("Home Down Payment Reserve");
        houseGoal.setDescription("Dedicated gold-tier reserve for future property closing costs.");
        houseGoal.setAmount(45000.0);
        houseGoal.setCurrentAmount(14500.0);
        houseGoal.setExpectedDate(today.plusMonths(12));
        houseGoal.setPriority(2);
        houseGoal.setActive(true);
        savingGoalRepository.save(houseGoal);

        SavingGoal travelGoal = new SavingGoal();
        travelGoal.setUser(demo);
        travelGoal.setTitle("Debt-Free Kyoto Sabbatical");
        travelGoal.setDescription("Pre-funded travel vault so vacation never triggers credit card debt.");
        travelGoal.setAmount(4800.0);
        travelGoal.setCurrentAmount(3900.0);
        travelGoal.setExpectedDate(today.plusMonths(3));
        travelGoal.setPriority(3);
        travelGoal.setActive(true);
        savingGoalRepository.save(travelGoal);
    }

    private UserCategory attachUserCategory(User user, String categoryId, double budget, double pct, int priority, String color) {
        Category cat = categoryRepository.findByCategoryId(categoryId).orElse(null);
        if (cat == null) return null;
        UserCategory uc = new UserCategory();
        uc.setUser(user);
        uc.setCategory(cat);
        uc.setBudget(budget);
        uc.setPercentAllocation(pct);
        uc.setPriority(priority);
        uc.setActive(true);
        uc.setColor(color);
        return userCategoryRepository.save(uc);
    }

    private void seedTx(User user, BankAccount acct, UserCategory uc, double amount, String merchant, String desc, LocalDate date) {
        Transaction tx = new Transaction();
        tx.setUser(user);
        tx.setBankAccount(acct);
        tx.setUserCategory(uc);
        tx.setCategory(uc != null ? uc.getCategory() : null);
        tx.setAmount(amount);
        tx.setMerchant(merchant);
        tx.setDescription(desc);
        tx.setTransactionDate(date);
        tx.setIsFixedExpense(false);
        tx.setPending(false);
        transactionRepository.save(tx);
    }
}
