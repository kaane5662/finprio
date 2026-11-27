package com.finprio.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finprio.dto.PlaidDtos;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class OpenAiCategorizationService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${finprio.openai.api-key:}")
    private String openAiApiKey;

    @Value("${finprio.openai.model:gpt-4o-mini}")
    private String openAiModel;

    public OpenAiCategorizationService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    public static class RawImportedTransaction {
        public String plaidTransactionId;
        public String merchant;
        public String description;
        public double amount;
        public String date;
        public String suggestedCategoryId;
        public boolean fixedExpense;
    }

    public static class AnalysisResult {
        public List<RawImportedTransaction> categorizedTransactions = new ArrayList<RawImportedTransaction>();
        public List<PlaidDtos.DetectedFixedExpense> detectedFixedExpenses = new ArrayList<PlaidDtos.DetectedFixedExpense>();
        public List<PlaidDtos.SuggestedGoalOpportunity> suggestedGoals = new ArrayList<PlaidDtos.SuggestedGoalOpportunity>();
        public String mode = "DETERMINISTIC_FALLBACK";
    }

    public AnalysisResult analyzeTransactions(List<RawImportedTransaction> rawTransactions) {
        if (openAiApiKey != null && !openAiApiKey.trim().isEmpty() && !rawTransactions.isEmpty()) {
            try {
                AnalysisResult aiResult = callOpenAi(rawTransactions);
                if (aiResult != null) {
                    return aiResult;
                }
            } catch (Exception ignored) {
                // Fall back to deterministic classifier if OpenAI is unreachable or quota-limited
            }
        }
        
        return runDeterministicAnalysis(rawTransactions);
    }

    private AnalysisResult callOpenAi(List<RawImportedTransaction> rawTransactions) throws Exception {
        StringBuilder txPrompt = new StringBuilder();
        for (RawImportedTransaction t : rawTransactions) {
            txPrompt.append(String.format("- id=%s | merchant=%s | amount=%.2f | date=%s | desc=%s\n",
                    t.plaidTransactionId, t.merchant, t.amount, t.date, t.description));
        }

        String systemPrompt = "You are FinPrio's financial categorization engine. Given bank transactions, return ONLY valid JSON with: "
                + "{ \"classifications\": [{\"plaidTransactionId\": string, \"categoryId\": one of [groceries,dining_out,transportation,healthcare,entertainment,shopping,travel,personal_care,education,emergency_buffer], \"isFixedExpense\": boolean}], "
                + "\"detectedFixedExpenses\": [{\"title\": string, \"merchant\": string, \"amount\": number, \"rationale\": string}], "
                + "\"suggestedGoals\": [{\"title\": string, \"categoryOrMerchant\": string, \"suggestedMonthlyTarget\": number, \"suggestedGoalAmount\": number, \"nudgeReason\": string}] }";

        Map<String, Object> body = new HashMap<String, Object>();
        body.put("model", openAiModel);
        body.put("response_format", Collections.singletonMap("type", "json_object"));

        List<Map<String, String>> messages = new ArrayList<Map<String, String>>();
        Map<String, String> sys = new HashMap<String, String>();
        sys.put("role", "system");
        sys.put("content", systemPrompt);
        Map<String, String> usr = new HashMap<String, String>();
        usr.put("role", "user");
        usr.put("content", txPrompt.toString());
        messages.add(sys);
        messages.add(usr);
        body.put("messages", messages);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(openAiApiKey.trim());

        ResponseEntity<String> resp = restTemplate.exchange(
                "https://api.openai.com/v1/chat/completions",
                HttpMethod.POST,
                new HttpEntity<Map<String, Object>>(body, headers),
                String.class
        );

        JsonNode root = objectMapper.readTree(resp.getBody());
        String content = root.path("choices").path(0).path("message").path("content").asText();
        JsonNode parsed = objectMapper.readTree(content);

        Map<String, RawImportedTransaction> byId = new HashMap<String, RawImportedTransaction>();
        for (RawImportedTransaction t : rawTransactions) {
            byId.put(t.plaidTransactionId, t);
        }

        for (JsonNode c : parsed.path("classifications")) {
            RawImportedTransaction tx = byId.get(c.path("plaidTransactionId").asText());
            if (tx != null) {
                tx.suggestedCategoryId = c.path("categoryId").asText("emergency_buffer");
                tx.fixedExpense = c.path("isFixedExpense").asBoolean(false);
            }
        }

        AnalysisResult result = new AnalysisResult();
        result.categorizedTransactions = rawTransactions;
        result.mode = "OPENAI_" + openAiModel.toUpperCase();

        for (JsonNode fe : parsed.path("detectedFixedExpenses")) {
            result.detectedFixedExpenses.add(new PlaidDtos.DetectedFixedExpense(
                    fe.path("title").asText(),
                    fe.path("merchant").asText(),
                    fe.path("amount").asDouble(),
                    fe.path("rationale").asText()
            ));
        }

        for (JsonNode sg : parsed.path("suggestedGoals")) {
            result.suggestedGoals.add(new PlaidDtos.SuggestedGoalOpportunity(
                    sg.path("title").asText(),
                    sg.path("categoryOrMerchant").asText(),
                    sg.path("suggestedMonthlyTarget").asDouble(),
                    sg.path("suggestedGoalAmount").asDouble(),
                    sg.path("nudgeReason").asText()
            ));
        }
        return result;
    }

    private AnalysisResult runDeterministicAnalysis(List<RawImportedTransaction> rawTransactions) {
        AnalysisResult result = new AnalysisResult();
        result.mode = "DETERMINISTIC_HEURISTIC";

        Map<String, Double> categoryTotals = new HashMap<String, Double>();
        Set<String> seenFixedMerchants = new HashSet<String>();

        for (RawImportedTransaction tx : rawTransactions) {
            String m = (tx.merchant + " " + (tx.description != null ? tx.description : "")).toLowerCase();
            if (m.contains("rent") || m.contains("mortgage") || m.contains("verizon") || m.contains("comcast")
                    || m.contains("geico") || m.contains("electric") || m.contains("insurance") || m.contains("netflix")) {
                tx.fixedExpense = true;
                tx.suggestedCategoryId = m.contains("netflix") ? "entertainment" : "emergency_buffer";
                if (!seenFixedMerchants.contains(tx.merchant)) {
                    seenFixedMerchants.add(tx.merchant);
                    result.detectedFixedExpenses.add(new PlaidDtos.DetectedFixedExpense(
                            tx.merchant,
                            tx.merchant,
                            tx.amount,
                            "Recurring fixed obligation detected from merchant pattern."
                    ));
                }
            } else if (m.contains("whole foods") || m.contains("trader joe") || m.contains("kroger") || m.contains("safeway") || m.contains("grocery")) {
                tx.suggestedCategoryId = "groceries";
            } else if (m.contains("uber eats") || m.contains("doordash") || m.contains("starbucks") || m.contains("coffee") || m.contains("sweetgreen") || m.contains("restaurant")) {
                tx.suggestedCategoryId = "dining_out";
            } else if (m.contains("shell") || m.contains("chevron") || m.contains("uber") || m.contains("lyft") || m.contains("metro") || m.contains("transit")) {
                tx.suggestedCategoryId = "transportation";
            } else if (m.contains("cvs") || m.contains("walgreens") || m.contains("pharmacy") || m.contains("clinic")) {
                tx.suggestedCategoryId = "healthcare";
            } else if (m.contains("amc") || m.contains("spotify") || m.contains("ticketmaster")) {
                tx.suggestedCategoryId = "entertainment";
            } else if (m.contains("amazon") || m.contains("target") || m.contains("nordstrom") || m.contains("apple")) {
                tx.suggestedCategoryId = "shopping";
            } else if (m.contains("delta") || m.contains("airbnb") || m.contains("hotel") || m.contains("united")) {
                tx.suggestedCategoryId = "travel";
            } else {
                tx.suggestedCategoryId = "emergency_buffer";
            }

            categoryTotals.put(tx.suggestedCategoryId, categoryTotals.getOrDefault(tx.suggestedCategoryId, 0.0) + tx.amount);
        }

        double diningTotal = categoryTotals.getOrDefault("dining_out", 0.0);
        if (diningTotal > 80.0) {
            double redirect = Math.round(diningTotal * 0.25 * 100.0) / 100.0;
            result.suggestedGoals.add(new PlaidDtos.SuggestedGoalOpportunity(
                    "Dining Surplus Shield",
                    "dining_out",
                    redirect,
                    Math.round(redirect * 6 * 100.0) / 100.0,
                    String.format("Redirecting 25%% of recent Dining Out ($%.2f) secures $%.2f/mo toward a 6-month buffer.", diningTotal, redirect)
            ));
        }

        double shoppingTotal = categoryTotals.getOrDefault("shopping", 0.0);
        if (shoppingTotal > 80.0) {
            double redirect = Math.round(shoppingTotal * 0.20 * 100.0) / 100.0;
            result.suggestedGoals.add(new PlaidDtos.SuggestedGoalOpportunity(
                    "Impulse-Free Reserve Vault",
                    "shopping",
                    redirect,
                    Math.round(redirect * 8 * 100.0) / 100.0,
                    String.format("Trimming 20%% of retail spend ($%.2f) protects $%.2f/mo for long-term financial security.", shoppingTotal, redirect)
            ));
        }

        result.categorizedTransactions = rawTransactions;
        return result;
    }
}
