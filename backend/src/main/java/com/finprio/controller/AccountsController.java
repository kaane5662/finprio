package com.finprio.controller;

import com.finprio.dto.FinanceDtos;
import com.finprio.dto.PlaidDtos;
import com.finprio.model.User;
import com.finprio.security.AuthInterceptor;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/Accounts")
public class AccountsController {

    private final AccountService accountService;

    public AccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping({"", "/"})
    @RequireAuth
    public ResponseEntity<List<FinanceDtos.BankAccountResponse>> list(@CurrentUser User user) {
        return ResponseEntity.ok(accountService.listAccounts(user));
    }

    @PostMapping("/oauth")
    @RequireAuth
    public ResponseEntity<PlaidDtos.PlaidAuthResponse> oauthUrl(
            @CurrentUser User user,
            @RequestBody(required = false) PlaidDtos.PlaidAuthRequest req) {
        return ResponseEntity.ok(accountService.getOAuthUrl(user, req));
    }

    @GetMapping("/callback")
    public ResponseEntity<PlaidDtos.PlaidImportResult> callbackGet(
            @RequestParam(required = false) String state,
            @RequestParam(name = "public_token", required = false) String publicToken,
            @RequestParam(required = false) String institution,
            HttpServletRequest request) {
        User currentUser = (User) request.getAttribute(AuthInterceptor.ATTR_CURRENT_USER);
        return ResponseEntity.ok(accountService.connectCallback(state, publicToken, institution, currentUser));
    }

    @PostMapping("/callback")
    @RequireAuth
    public ResponseEntity<PlaidDtos.PlaidImportResult> callbackPost(
            @CurrentUser User user,
            @RequestBody(required = false) Map<String, String> payload) {
        String state = payload != null ? payload.get("state") : null;
        String publicToken = payload != null ? payload.get("public_token") : null;
        String institution = payload != null ? payload.get("institution") : null;
        return ResponseEntity.ok(accountService.connectCallback(state, publicToken, institution, user));
    }

    @DeleteMapping("/{account_id}")
    @RequireAuth
    public ResponseEntity<Map<String, String>> remove(
            @CurrentUser User user,
            @PathVariable("account_id") Long accountId) {
        accountService.removeAccount(user, accountId);
        return ResponseEntity.ok(Collections.singletonMap("message", "Bank account disconnected."));
    }
}
