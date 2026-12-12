package com.finprio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.servlet.http.Cookie;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class FinPrioIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void protectedRoutesRejectUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/Info"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/Category/my-categories"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/SavingGoal"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void fullEndToEndFlowWorksWithStatefulJwtCookie() throws Exception {
        // 1. Public defaults and category catalog
        mockMvc.perform(get("/Category/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(10))));

        mockMvc.perform(get("/Defaults/fixed-income"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].income_id", notNullValue()));

        // 2. Signup and receive stateful cookie
        Map<String, Object> signupBody = new HashMap<String, Object>();
        signupBody.put("email", "alice@finprio.test");
        signupBody.put("password", "SecurePass123!");
        signupBody.put("fullName", "Alice Secure");
        signupBody.put("budget", 4500.0);

        MvcResult signupRes = mockMvc.perform(post("/Auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(signupBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.user.email", is("alice@finprio.test")))
                .andReturn();

        Cookie authCookie = signupRes.getResponse().getCookie("finprio_token");
        assertNotNull(authCookie);

        // 3. Verify @RequireAuth works with cookie
        mockMvc.perform(get("/Auth/me").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName", is("Alice Secure")));

        // 4. Add Fixed Income
        Map<String, Object> incomeBody = new HashMap<String, Object>();
        incomeBody.put("incomeId", "primary_salary");
        incomeBody.put("title", "Engineering Salary");
        incomeBody.put("amount", 6000.0);
        incomeBody.put("frequency", "MONTHLY");

        mockMvc.perform(post("/FixedIncome").cookie(authCookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(incomeBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.monthlyEquivalent", is(6000.0)));

        // 5. Create existing category + custom category
        Map<String, Object> catBody = new HashMap<String, Object>();
        catBody.put("categoryId", "groceries");
        catBody.put("budget", 400.0);
        catBody.put("percentAllocation", 10.0);
        catBody.put("priority", 1);

        MvcResult catRes = mockMvc.perform(post("/Category/create").cookie(authCookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(catBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId", is("groceries")))
                .andReturn();

        long userCatId = objectMapper.readTree(catRes.getResponse().getContentAsString()).path("id").asLong();

        Map<String, Object> customCatBody = new HashMap<String, Object>();
        customCatBody.put("title", "Pet Care Vault");
        customCatBody.put("label", "Pets");
        customCatBody.put("description", "Vet and pet food guard");
        customCatBody.put("budget", 150.0);

        mockMvc.perform(post("/Category/create?custom=true").cookie(authCookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(customCatBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isCustom", is(true)));

        // Update user category
        Map<String, Object> updateCat = new HashMap<String, Object>();
        updateCat.put("budget", 450.0);
        mockMvc.perform(put("/Category/my-categories/" + userCatId).cookie(authCookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateCat)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.budget", is(450.0)));

        // 6. Plaid OAuth + Callback import
        MvcResult oauthRes = mockMvc.perform(post("/Plaid/import/auth").cookie(authCookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"institutionName\":\"Mercury Vault\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.state", notNullValue()))
                .andReturn();

        String state = objectMapper.readTree(oauthRes.getResponse().getContentAsString()).path("state").asText();
        mockMvc.perform(get("/Plaid/import/callback")
                .param("state", state)
                .param("public_token", "public-sandbox-demo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importedTransactions", greaterThanOrEqualTo(1)));

        // 6b. Import within explicit date range & daysBack
        LocalDate rangeEnd = LocalDate.now();
        LocalDate rangeStart = rangeEnd.minusDays(10);
        mockMvc.perform(get("/Plaid/import").cookie(authCookie)
                .param("startDate", rangeStart.toString())
                .param("endDate", rangeEnd.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate", is(rangeStart.toString())))
                .andExpect(jsonPath("$.endDate", is(rangeEnd.toString())));

        mockMvc.perform(get("/Plaid/import").cookie(authCookie)
                .param("daysBack", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate", is(rangeEnd.minusDays(7).toString())));

        // 7. Search Transactions
        mockMvc.perform(get("/Transactions").cookie(authCookie).param("q", "Whole Foods"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems", greaterThanOrEqualTo(1)));

        // 8. Saving Goal + on_track projection
        Map<String, Object> goalBody = new HashMap<String, Object>();
        goalBody.put("title", "Emergency Reserve");
        goalBody.put("description", "Protect 6 months of runway");
        goalBody.put("amount", 10000.0);
        goalBody.put("currentAmount", 2500.0);
        goalBody.put("expectedDate", LocalDate.now().plusMonths(6).toString());

        MvcResult goalRes = mockMvc.perform(post("/SavingGoal").cookie(authCookie)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(goalBody)))
                .andExpect(status().isCreated())
                .andReturn();

        long goalId = objectMapper.readTree(goalRes.getResponse().getContentAsString()).path("id").asLong();

        mockMvc.perform(get("/SavingGoal/" + goalId + "/on_track").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trajectory", hasSize(greaterThan(2))))
                .andExpect(jsonPath("$.status", notNullValue()));

        // 9. Info endpoints
        mockMvc.perform(get("/Info").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalFixedIncome", is(6000.0)));
        mockMvc.perform(get("/Info/Cash-flow").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flow", not(empty())));
        mockMvc.perform(get("/Info/Categories").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories", not(empty())));
        mockMvc.perform(get("/Info/spending").cookie(authCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.points", not(empty())));

        // 10. Signout revokes stateful JWT session
        mockMvc.perform(put("/Auth/signout").cookie(authCookie))
                .andExpect(status().isOk());

        mockMvc.perform(get("/Auth/me").cookie(authCookie))
                .andExpect(status().isUnauthorized());
    }

    private Cookie signup(String email) throws Exception {
        Map<String, Object> body = new HashMap<String, Object>();
        body.put("email", email);
        body.put("password", "SecurePass123!");
        body.put("fullName", "Test User");
        MvcResult res = mockMvc.perform(post("/Auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();
        return res.getResponse().getCookie("finprio_token");
    }

    @Test
    public void usersCanCorrectATransactionsCategory() throws Exception {
        Cookie owner = signup("recat-owner@finprio.test");
        Cookie stranger = signup("recat-stranger@finprio.test");

        Map<String, Object> txBody = new HashMap<String, Object>();
        txBody.put("merchant", "Corner Cafe");
        txBody.put("amount", 42.5);
        txBody.put("categoryId", "groceries");
        MvcResult txRes = mockMvc.perform(post("/Transactions").cookie(owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(txBody)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categoryId", is("groceries")))
                .andReturn();
        long txId = objectMapper.readTree(txRes.getResponse().getContentAsString()).path("id").asLong();

        mockMvc.perform(put("/Transactions/" + txId).cookie(owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":\"dining_out\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId", is("dining_out")));

        // The change sticks and shows up in the spending breakdown.
        mockMvc.perform(get("/Transactions").cookie(owner).param("categoryId", "dining_out"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems", is(1)));
        mockMvc.perform(get("/Info/Categories").cookie(owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categories[?(@.categoryId == 'dining_out')].averageMonthlySpent", contains(42.5)))
                .andExpect(jsonPath("$.averageMonthlySpending", is(42.5)));

        mockMvc.perform(put("/Transactions/" + txId).cookie(owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":\"uncategorized\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryId", is("uncategorized")));

        mockMvc.perform(put("/Transactions/" + txId).cookie(owner)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":\"not_a_real_category\"}"))
                .andExpect(status().isNotFound());

        // Another user can't touch it.
        mockMvc.perform(put("/Transactions/" + txId).cookie(stranger)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"categoryId\":\"dining_out\"}"))
                .andExpect(status().isNotFound());
    }
}
