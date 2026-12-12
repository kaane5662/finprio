package com.finprio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finprio.dto.FinanceDtos;
import com.finprio.dto.PlaidDtos;
import com.finprio.dto.PlaidDtos.PlaidAuthResponse;
import com.finprio.model.*;
import com.finprio.repository.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;


import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;


@Service
public class PlaidService {

    /** Automatic syncs (on page load) run at most this often; a forced sync ignores it. */
    static final Duration AUTO_SYNC_INTERVAL = Duration.ofHours(1);
    /** How far back to look when the user has no Plaid transactions yet. */
    static final int FIRST_SYNC_MONTHS = 2;

    /** One lock per user so overlapping page loads don't import the same transactions twice. */
    private final ConcurrentHashMap<Long, Object> syncLocks = new ConcurrentHashMap<Long, Object>();

    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserCategoryRepository userCategoryRepository;
    private final FixedExpenseRepository fixedExpenseRepository;
    private final SavingGoalRepository savingGoalRepository;
    private final UserRepository userRepository;
    private final OpenAiCategorizationService openAiService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    @Value("${finprio.plaid.client-id:}")
    private String plaidClientId;

    @Value("${finprio.plaid.secret:}")
    private String plaidSecret;

    @Value("${finprio.plaid.env:sandbox}")
    private String plaidEnv;

    @Value("${finprio.plaid.redirect-uri:http://localhost:8080/Plaid/import/callback}")
    private String plaidRedirectUri;

    @Value("${finprio.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    public PlaidService(BankAccountRepository bankAccountRepository,
                        TransactionRepository transactionRepository,
                        CategoryRepository categoryRepository,
                        UserCategoryRepository userCategoryRepository,
                        FixedExpenseRepository fixedExpenseRepository,
                        SavingGoalRepository savingGoalRepository,
                        UserRepository userRepository,
                        OpenAiCategorizationService openAiService,
                        RestTemplate restTemplate,
                        ObjectMapper objectMapper
                    
                    ) {
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userCategoryRepository = userCategoryRepository;
        this.fixedExpenseRepository = fixedExpenseRepository;
        this.savingGoalRepository = savingGoalRepository;
        this.userRepository = userRepository;
        this.openAiService = openAiService;
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;

    }

    public PlaidDtos.PlaidAuthResponse createOAuthRequest(User user, PlaidDtos.PlaidAuthRequest req) {
        String statePayload = user.getId() + ":" + UUID.randomUUID().toString();
        String encodedState = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(statePayload.getBytes(StandardCharsets.UTF_8));

        String redirect = (req != null && req.getRedirectUri() != null && !req.getRedirectUri().trim().isEmpty())
                ? req.getRedirectUri().trim()
                : plaidRedirectUri;

        if (isPlaidConfigured()) {
            System.out.println("Plaid is configured");
            try {
                RestTemplate restTemplate = new RestTemplate();

                Map<String, Object> body = new HashMap<>();

                body.put("client_id", plaidClientId);
                body.put("secret", plaidSecret);
                body.put("client_name", "FinPrio");
                body.put("language", "en");
                body.put("country_codes", Arrays.asList("US"));
                body.put("products", Arrays.asList("transactions"));
                body.put("redirect_uri", plaidRedirectUri);
                System.out.println("Redirect uri "+plaidRedirectUri);
                body.put("user", Collections.singletonMap(
                    "client_user_id", user.getId().toString()
                ));

                JsonNode response = restTemplate.postForObject(
                    "https://" + plaidEnv + ".plaid.com/link/token/create",
                    body,
                    JsonNode.class
                );

                String linkToken = response.get("link_token").asText();

                return new PlaidDtos.PlaidAuthResponse(linkToken, null, encodedState, false);
            } catch (Exception ignored) {
                // Fall back to sandbox simulation below
                System.out.print("Error has occured"+ ignored.toString());
            }
        }

        String institution = (req != null && req.getInstitutionName() != null && !req.getInstitutionName().trim().isEmpty())
                ? req.getInstitutionName().trim()
                : "Plaid Sandbox Bank";
        String linkToken = "link-sandbox-" + UUID.randomUUID().toString().substring(0, 12);
        String oauthUrl = String.format("/Plaid/import/callback?state=%s&public_token=public-sandbox-demo&institution=%s",
                encodedState, institution.replace(" ", "%20"));

        return new PlaidDtos.PlaidAuthResponse(linkToken, oauthUrl, encodedState, true);
    }

    @Transactional
    public PlaidDtos.PlaidImportResult handleCallback(String state, String publicToken, String institutionName, User authenticatedUser) {
        Long userId = resolveUserIdFromState(state, authenticatedUser);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found for Plaid state"));

        String accessToken = "access-sim-" + UUID.randomUUID().toString().substring(0, 10);
        String itemId = "item-" + UUID.randomUUID().toString().substring(0, 8);
        String inst = (institutionName != null && !institutionName.trim().isEmpty()) ? institutionName.trim() : "Chase Security Vault";
        String acctName = "Checking Reserve";
        String acctMask = String.valueOf(1000 + Math.abs(user.getId().intValue() * 7919) % 8999);
        double currentBalance = 6450.00;
        double availableBalance = 6200.00;
        JsonNode plaidAccounts = null;

        if (isPlaidConfigured() && publicToken != null && !publicToken.contains("demo")) {
            try {
                Map<String, Object> exchangeBody = new HashMap<String, Object>();
                exchangeBody.put("client_id", plaidClientId);
                exchangeBody.put("secret", plaidSecret);
                exchangeBody.put("public_token", publicToken);
                ResponseEntity<String> exResp = restTemplate.postForEntity(
                        getPlaidBaseUrl() + "/item/public_token/exchange",
                        new HttpEntity<Map<String, Object>>(exchangeBody, jsonHeaders()),
                        String.class
                );
                JsonNode exNode = objectMapper.readTree(exResp.getBody());
                accessToken = exNode.path("access_token").asText(accessToken);
                itemId = exNode.path("item_id").asText(itemId);
                System.out.println("Access token"+ accessToken);
                Map<String, Object> accountsBody = new HashMap<String, Object>();
                accountsBody.put("client_id", plaidClientId);
                accountsBody.put("secret", plaidSecret);
                accountsBody.put("access_token", accessToken);
                ResponseEntity<String> accountsResp = restTemplate.postForEntity(
                        getPlaidBaseUrl() + "/accounts/get",
                        new HttpEntity<Map<String, Object>>(accountsBody, jsonHeaders()),
                        String.class
                );
                plaidAccounts = objectMapper.readTree(accountsResp.getBody()).path("accounts");
            } catch (Exception ignored) {
                // Keep simulated sandbox token if Plaid exchange fails in offline mode
            }
        }

        List<BankAccount> savedAccounts = new ArrayList<BankAccount>();
        if (plaidAccounts != null && plaidAccounts.isArray() && !plaidAccounts.isEmpty()) {
            for (JsonNode plaidAccount : plaidAccounts) {
                JsonNode balances = plaidAccount.path("balances");
                BankAccount account = new BankAccount();
                account.setUser(user);
                account.setAccessToken(accessToken);
                account.setRefreshToken("refresh-" + UUID.randomUUID().toString().substring(0, 8));
                account.setProvider("plaid");
                account.setItemId(itemId);
                account.setAccountId(plaidAccount.path("account_id").asText("acct-" + UUID.randomUUID().toString().substring(0, 8)));
                account.setInstitutionName(inst);
                account.setAccountName(plaidAccount.path("name").asText(acctName));
                account.setAccountMask(plaidAccount.path("mask").asText(acctMask));
                account.setAccountType(plaidAccount.path("type").asText("depository"));
                account.setAccountSubtype(plaidAccount.path("subtype").asText("checking"));
                account.setCurrentBalance(balances.path("current").isNumber() ? balances.path("current").asDouble() : currentBalance);
                account.setAvailableBalance(balances.path("available").isNumber() ? balances.path("available").asDouble() : availableBalance);
                account.setLastSyncedAt(Instant.now());
                savedAccounts.add(bankAccountRepository.save(account));
            }
        } else {
            BankAccount account = new BankAccount();
            account.setUser(user);
            account.setAccessToken(accessToken);
            account.setRefreshToken("refresh-" + UUID.randomUUID().toString().substring(0, 8));
            account.setProvider("plaid");
            account.setItemId(itemId);
            account.setAccountId("acct-" + UUID.randomUUID().toString().substring(0, 8));
            account.setInstitutionName(inst);
            account.setAccountName(acctName);
            account.setAccountMask(acctMask);
            account.setAccountType("depository");
            account.setAccountSubtype("checking");
            account.setCurrentBalance(currentBalance);
            account.setAvailableBalance(availableBalance);
            account.setLastSyncedAt(Instant.now());
            savedAccounts.add(bankAccountRepository.save(account));
        }
        BankAccount account = savedAccounts.get(0);

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(2);
        return importTransactionsForRange(user, account, start, end, true);
    }



    /**
     * Imports transactions posted since the user's most recent Plaid transaction, at most once per
     * {@link #AUTO_SYNC_INTERVAL} unless {@code force} is set. The window starts on the date of that
     * transaction, not the day after: Plaid dates have no time, so later transactions from the same
     * day would otherwise be missed. Already-imported transactions are skipped by their Plaid id.
     * Users without a previous Plaid transaction get the last {@link #FIRST_SYNC_MONTHS} months.
     */
    public PlaidDtos.PlaidSyncResult syncSinceLastImport(User user, boolean force) {
        Object lock = syncLocks.computeIfAbsent(user.getId(), id -> new Object());
        synchronized (lock) {
            PlaidDtos.PlaidSyncResult res = new PlaidDtos.PlaidSyncResult();
            List<BankAccount> accounts = bankAccountRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
            if (accounts.isEmpty()) {
                res.setStatus(PlaidDtos.PlaidSyncResult.NO_ACCOUNTS);
                res.setMessage("Connect a bank account to sync transactions.");
                return res;
            }

            Instant lastSynced = null;
            for (BankAccount acc : accounts) {
                Instant t = acc.getLastSyncedAt();
                if (t != null && (lastSynced == null || t.isAfter(lastSynced))) lastSynced = t;
            }
            Instant now = Instant.now();
            if (!force && lastSynced != null && lastSynced.plus(AUTO_SYNC_INTERVAL).isAfter(now)) {
                res.setStatus(PlaidDtos.PlaidSyncResult.SKIPPED_RECENT);
                res.setLastSyncedAt(lastSynced);
                res.setNextAutoSyncAt(lastSynced.plus(AUTO_SYNC_INTERVAL));
                res.setMessage("Transactions were synced less than an hour ago.");
                return res;
            }

            LocalDate today = LocalDate.now();
            LocalDate since = transactionRepository
                    .findFirstByUserIdAndPlaidTransactionIdIsNotNullOrderByTransactionDateDesc(user.getId())
                    .map(Transaction::getTransactionDate)
                    .orElse(today.minusMonths(FIRST_SYNC_MONTHS));
            if (since.isAfter(today)) since = today;

            PlaidDtos.PlaidImportResult imported = importForPeriod(user, null, null, since, today);
            res.setStatus(PlaidDtos.PlaidSyncResult.SYNCED);
            res.setSyncedFrom(since.toString());
            res.setImportedTransactions(imported.getImportedTransactions());
            res.setLastSyncedAt(now);
            res.setNextAutoSyncAt(now.plus(AUTO_SYNC_INTERVAL));
            res.setImport(imported);
            res.setMessage(imported.getImportedTransactions() == 0
                    ? "You're up to date. No new transactions since " + since + "."
                    : String.format("Imported %d new transaction(s) since %s.", imported.getImportedTransactions(), since));
            return res;
        }
    }

    @Transactional
    public PlaidDtos.PlaidImportResult importIncremental(User user, Integer monthsBack) {
        return importForPeriod(user, monthsBack, null, null, null);
    }

    @Transactional
    public PlaidDtos.PlaidImportResult importForPeriod(
            User user,
            Integer monthsBack,
            Integer daysBack,
            LocalDate startDate,
            LocalDate endDate) {
        List<BankAccount> userAccounts = bankAccountRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        if (userAccounts.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Connect a bank account before importing transactions.");
        }

        LocalDate end = endDate != null ? endDate : LocalDate.now();
        LocalDate start;
        if (startDate != null) {
            if (startDate.isAfter(end)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date cannot be after end date.");
            }
            start = startDate;
        } else if (daysBack != null && daysBack > 0) {
            start = end.minusDays(daysBack);
        } else if (monthsBack != null && monthsBack > 0) {
            start = end.minusMonths(monthsBack);
        } else {
            Optional<Transaction> latest = transactionRepository.findFirstByUserIdOrderByCreatedAtDesc(user.getId());
            if (latest.isPresent() && latest.get().getCreatedAt() != null) {
                start = latest.get().getCreatedAt().atZone(ZoneOffset.UTC).toLocalDate();
            } else {
                start = end.minusMonths(1);
            }
        }

        // Group by unique accessToken so each connected Plaid Item is synced once per period
        Map<String, BankAccount> uniqueItems = new LinkedHashMap<String, BankAccount>();
        for (BankAccount acc : userAccounts) {
            acc.setLastSyncedAt(Instant.now());
            bankAccountRepository.save(acc);
            if (!uniqueItems.containsKey(acc.getAccessToken())) {
                uniqueItems.put(acc.getAccessToken(), acc);
            }
        }

        int totalImported = 0;
        int totalFixedAdded = 0;
        List<PlaidDtos.DetectedFixedExpense> allFixed = new ArrayList<PlaidDtos.DetectedFixedExpense>();
        List<PlaidDtos.SuggestedGoalOpportunity> allGoals = new ArrayList<PlaidDtos.SuggestedGoalOpportunity>();
        String mode = "DETERMINISTIC_HEURISTIC";
        BankAccount primaryAccount = userAccounts.get(0);

        for (BankAccount itemAccount : uniqueItems.values()) {
            PlaidDtos.PlaidImportResult partial = importTransactionsForRange(user, itemAccount, start, end, false);
            totalImported += partial.getImportedTransactions();
            totalFixedAdded += partial.getDetectedFixedExpensesCount();
            if (partial.getDetectedFixedExpenses() != null) allFixed.addAll(partial.getDetectedFixedExpenses());
            if (partial.getSuggestedGoals() != null) allGoals.addAll(partial.getSuggestedGoals());
            mode = partial.getAnalyzerMode();
        }

        PlaidDtos.PlaidImportResult combined = new PlaidDtos.PlaidImportResult();
        combined.setImportedTransactions(totalImported);
        combined.setDetectedFixedExpensesCount(totalFixedAdded);
        combined.setDetectedFixedExpenses(allFixed);
        combined.setSuggestedGoals(allGoals);
        combined.setAccount(FinanceDtos.BankAccountResponse.from(primaryAccount));
        combined.setAnalyzerMode(mode);
        combined.setStartDate(start.toString());
        combined.setEndDate(end.toString());
        combined.setMessage(String.format("Imported %d transaction(s) from %s to %s (%d fixed expense(s) detected via %s).",
                totalImported, start, end, allFixed.size(), mode));
        return combined;
    }

    private PlaidDtos.PlaidImportResult importTransactionsForRange(
            User user, BankAccount account, LocalDate start, LocalDate end, boolean createSuggestedGoals) {

        List<OpenAiCategorizationService.RawImportedTransaction> rawList = fetchPlaidOrSimulatedTransactions(account, start, end);
        OpenAiCategorizationService.AnalysisResult analysis = openAiService.analyzeTransactions(rawList);

        int importedCount = 0;
        for (OpenAiCategorizationService.RawImportedTransaction raw : analysis.categorizedTransactions) {
            if (raw.plaidTransactionId != null
                    && transactionRepository.existsByUserIdAndPlaidTransactionId(user.getId(), raw.plaidTransactionId)) {
                continue;
            }
            Category category = categoryRepository.findByCategoryId(raw.suggestedCategoryId)
                    .orElseGet(() -> categoryRepository.findByCategoryId("emergency_buffer").orElse(null));
            UserCategory uc = category != null
                    ? userCategoryRepository.findByUserIdAndCategoryId(user.getId(), category.getId()).orElse(null)
                    : null;

            Transaction tx = new Transaction();
            tx.setUser(user);
            tx.setBankAccount(account);
            tx.setCategory(category);
            tx.setUserCategory(uc);
            tx.setAmount(raw.amount);
            tx.setMerchant(raw.merchant);
            tx.setDescription(raw.description);
            tx.setTransactionDate(LocalDate.parse(raw.date));
            tx.setPlaidTransactionId(raw.plaidTransactionId);
            tx.setIsFixedExpense(raw.fixedExpense);
            tx.setPending(false);
            transactionRepository.save(tx);
            importedCount++;
        }

        int fixedAdded = 0;
        for (PlaidDtos.DetectedFixedExpense dfe : analysis.detectedFixedExpenses) {
            if (!fixedExpenseRepository.existsByUserIdAndTitleIgnoreCase(user.getId(), dfe.getTitle())) {
                FixedExpense fe = new FixedExpense();
                fe.setUser(user);
                fe.setExpenseId("plaid_detected");
                fe.setTitle(dfe.getTitle());
                fe.setDescription(dfe.getRationale());
                fe.setAmount(dfe.getAmount());
                fe.setFrequency("MONTHLY");
                fe.setActive(true);
                fixedExpenseRepository.save(fe);
                fixedAdded++;
            }
        }

        if (createSuggestedGoals && savingGoalRepository.findByUserIdOrderByPriorityAscExpectedDateAsc(user.getId()).isEmpty()) {
            for (PlaidDtos.SuggestedGoalOpportunity opp : analysis.suggestedGoals) {
                SavingGoal goal = new SavingGoal();
                goal.setUser(user);
                goal.setTitle(opp.getTitle());
                goal.setDescription(opp.getNudgeReason());
                goal.setAmount(opp.getSuggestedGoalAmount());
                goal.setCurrentAmount(0.0);
                goal.setExpectedDate(LocalDate.now().plusMonths(6));
                goal.setPriority(1);
                goal.setActive(true);
                savingGoalRepository.save(goal);
            }
        }

        PlaidDtos.PlaidImportResult result = new PlaidDtos.PlaidImportResult();
        result.setImportedTransactions(importedCount);
        result.setDetectedFixedExpensesCount(fixedAdded);
        result.setDetectedFixedExpenses(analysis.detectedFixedExpenses);
        result.setSuggestedGoals(analysis.suggestedGoals);
        result.setAccount(FinanceDtos.BankAccountResponse.from(account));
        result.setAnalyzerMode(analysis.mode);
        result.setStartDate(start.toString());
        result.setEndDate(end.toString());
        result.setMessage(String.format("Imported %d transactions from %s to %s and identified %d fixed expense(s) via %s.",
                importedCount, start, end, analysis.detectedFixedExpenses.size(), analysis.mode));
        return result;
    }

    private List<OpenAiCategorizationService.RawImportedTransaction> fetchPlaidOrSimulatedTransactions(
            BankAccount account, LocalDate start, LocalDate end) {

        if (isPlaidConfigured() && account.getAccessToken() != null
                && !account.getAccessToken().contains("demo")
                && !account.getAccessToken().startsWith("access-sim-")) {
            try {
                Map<String, Object> body = new HashMap<String, Object>();
                body.put("client_id", plaidClientId);
                body.put("secret", plaidSecret);
                body.put("access_token", account.getAccessToken());
                body.put("start_date", start.toString());
                body.put("end_date", end.toString());
                ResponseEntity<String> resp = restTemplate.postForEntity(
                        getPlaidBaseUrl() + "/transactions/get",
                        new HttpEntity<Map<String, Object>>(body, jsonHeaders()),
                        String.class
                );
                JsonNode root = objectMapper.readTree(resp.getBody());
                List<OpenAiCategorizationService.RawImportedTransaction> out = new ArrayList<OpenAiCategorizationService.RawImportedTransaction>();
                for (JsonNode t : root.path("transactions")) {
                    double amt = t.path("amount").asDouble();
                    if (amt <= 0) continue;
                    OpenAiCategorizationService.RawImportedTransaction item = new OpenAiCategorizationService.RawImportedTransaction();
                    item.plaidTransactionId = t.path("transaction_id").asText();
                    item.merchant = t.path("merchant_name").asText(t.path("name").asText("Merchant"));
                    item.description = t.path("name").asText();
                    item.amount = amt;
                    item.date = t.path("date").asText(end.toString());
                    out.add(item);
                }
                if (!out.isEmpty()) return out;
            } catch (Exception ignored) {
                // Fall back to sandbox transactions
                System.out.print("Error has occured"+ ignored.toString());
            }
        }

        List<OpenAiCategorizationService.RawImportedTransaction> allSim = new ArrayList<OpenAiCategorizationService.RawImportedTransaction>();
        LocalDate d1 = end.minusDays(2);
        LocalDate d2 = end.minusDays(5);
        LocalDate d3 = end.minusDays(9);
        LocalDate d4 = end.minusDays(14);
        LocalDate d5 = end.minusDays(21);
        LocalDate d6 = end.minusDays(34);

        allSim.add(makeSimTx("plaid-sim-" + d1 + "-wf", "Whole Foods Market", "Grocery delivery", 94.30, d1));
        allSim.add(makeSimTx("plaid-sim-" + d2 + "-ue", "Uber Eats", "Takeout dinner", 48.75, d2));
        allSim.add(makeSimTx("plaid-sim-" + d3 + "-sb", "Starbucks Coffee", "Morning espresso & pastry", 14.20, d3));
        allSim.add(makeSimTx("plaid-sim-" + d4 + "-amz", "Amazon Prime", "Home office supplies", 87.60, d4));
        allSim.add(makeSimTx("plaid-sim-" + d5 + "-ver", "Verizon Wireless", "Monthly cellular autopay", 85.00, d5));
        allSim.add(makeSimTx("plaid-sim-" + d6 + "-gei", "Geico Auto Insurance", "Monthly insurance premium", 142.00, d6));

        List<OpenAiCategorizationService.RawImportedTransaction> filtered = new ArrayList<OpenAiCategorizationService.RawImportedTransaction>();
        for (OpenAiCategorizationService.RawImportedTransaction tx : allSim) {
            LocalDate txDate = LocalDate.parse(tx.date);
            if (!txDate.isBefore(start) && !txDate.isAfter(end)) {
                filtered.add(tx);
            }
        }
        return filtered;
    }

    private OpenAiCategorizationService.RawImportedTransaction makeSimTx(String id, String merchant, String desc, double amt, LocalDate date) {
        OpenAiCategorizationService.RawImportedTransaction t = new OpenAiCategorizationService.RawImportedTransaction();
        t.plaidTransactionId = id;
        t.merchant = merchant;
        t.description = desc;
        t.amount = amt;
        t.date = date.toString();
        return t;
    }

    private Long resolveUserIdFromState(String state, User authenticatedUser) {
        if (state != null && !state.trim().isEmpty()) {
            try {
                String decoded = new String(Base64.getUrlDecoder().decode(state.trim()), StandardCharsets.UTF_8);
                String[] parts = decoded.split(":");
                return Long.valueOf(parts[0]);
            } catch (Exception ignored) {
                try {
                    return Long.valueOf(state.trim());
                } catch (Exception ignored2) {
                    // fall through
                }
            }
        }
        if (authenticatedUser != null) {
            return authenticatedUser.getId();
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing or invalid OAuth state containing user_id");
    }

    

    private boolean isPlaidConfigured() {
        return plaidClientId != null && !plaidClientId.trim().isEmpty()
                && plaidSecret != null && !plaidSecret.trim().isEmpty();
    }

    private String getPlaidBaseUrl() {
        if ("production".equalsIgnoreCase(plaidEnv)) return "https://production.plaid.com";
        if ("development".equalsIgnoreCase(plaidEnv)) return "https://development.plaid.com";
        return "https://sandbox.plaid.com";
    }

    private HttpHeaders jsonHeaders() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        return h;
    }
}
