package com.finprio;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finprio.model.BankAccount;
import com.finprio.repository.BankAccountRepository;
import com.finprio.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.servlet.http.Cookie;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PlaidSyncIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private BankAccountRepository bankAccountRepository;
    @Autowired private UserRepository userRepository;

    private Cookie signup(String email) throws Exception {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("email", email);
        body.put("password", "SecurePass123!");
        body.put("fullName", "Sync Tester");
        MvcResult res = mockMvc.perform(post("/Auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();
        return res.getResponse().getCookie("finprio_token");
    }

    private void connectSandboxBank(Cookie cookie) throws Exception {
        MvcResult oauth = mockMvc.perform(post("/Plaid/import/auth").cookie(cookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"institutionName\":\"Sync Bank\"}"))
                .andExpect(status().isOk())
                .andReturn();
        String state = objectMapper.readTree(oauth.getResponse().getContentAsString()).path("state").asText();
        mockMvc.perform(get("/Plaid/import/callback").param("state", state).param("public_token", "public-sandbox-demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedTransactions", greaterThanOrEqualTo(1)));
    }

    private void markLastSynced(String email, Instant when) {
        Long userId = userRepository.findByEmailIgnoreCase(email).get().getId();
        for (BankAccount acc : bankAccountRepository.findByUserIdOrderByCreatedAtDesc(userId)) {
            acc.setLastSyncedAt(when);
            bankAccountRepository.save(acc);
        }
    }

    @Test
    public void syncWithoutABankAccountDoesNothing() throws Exception {
        Cookie cookie = signup("sync-none@finprio.test");
        mockMvc.perform(post("/Plaid/sync").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("NO_ACCOUNTS")));
    }

    @Test
    public void syncRunsAtMostHourlyUnlessForcedAndStartsFromTheLatestPlaidTransaction() throws Exception {
        String email = "sync-hourly@finprio.test";
        Cookie cookie = signup(email);
        connectSandboxBank(cookie); // imports sandbox transactions, the newest dated 2 days ago

        // A newer manual transaction must not move the sync window: only Plaid transactions count.
        Map<String, Object> manual = new HashMap<String, Object>();
        manual.put("merchant", "Cash purchase");
        manual.put("amount", 12.0);
        manual.put("transactionDate", LocalDate.now().toString());
        mockMvc.perform(post("/Transactions").cookie(cookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(manual)))
                .andExpect(status().isCreated());

        String latestPlaidDate = LocalDate.now().minusDays(2).toString();

        // Connecting just synced, so a page-load sync is skipped.
        mockMvc.perform(post("/Plaid/sync").cookie(cookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SKIPPED_RECENT")))
                .andExpect(jsonPath("$.nextAutoSyncAt", notNullValue()));

        // Forcing runs it anyway, from the latest Plaid transaction's date, without duplicating anything.
        mockMvc.perform(post("/Plaid/sync").cookie(cookie).param("force", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("SYNCED")))
                .andExpect(jsonPath("$.syncedFrom", is(latestPlaidDate)))
                .andExpect(jsonPath("$.importedTransactions", is(0)))
                .andExpect(jsonPath("$.import.startDate", is(latestPlaidDate)))
                .andExpect(jsonPath("$.import.endDate", is(LocalDate.now().toString())));

        // ...which restarts the hour.
        mockMvc.perform(post("/Plaid/sync").cookie(cookie))
                .andExpect(jsonPath("$.status", is("SKIPPED_RECENT")));

        // Once the last sync is over an hour old, a page-load sync runs on its own.
        markLastSynced(email, Instant.now().minus(Duration.ofMinutes(61)));
        mockMvc.perform(post("/Plaid/sync").cookie(cookie))
                .andExpect(jsonPath("$.status", is("SYNCED")))
                .andExpect(jsonPath("$.syncedFrom", is(latestPlaidDate)));
    }

    @Test
    public void syncRequiresLogin() throws Exception {
        mockMvc.perform(post("/Plaid/sync")).andExpect(status().isUnauthorized());
    }
}
