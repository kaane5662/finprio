package com.finprio.controller;

import com.finprio.dto.PlaidDtos;
import com.finprio.model.User;
import com.finprio.security.AuthInterceptor;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.PlaidService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;

@RestController
@RequestMapping("/Plaid")
public class PlaidController {

    private final PlaidService plaidService;

    public PlaidController(PlaidService plaidService) {
        this.plaidService = plaidService;
    }

    @PostMapping("/import/auth")
    @RequireAuth
    public ResponseEntity<PlaidDtos.PlaidAuthResponse> createOAuth(
            @CurrentUser User user,
            @RequestBody(required = false) PlaidDtos.PlaidAuthRequest req) {
        return ResponseEntity.ok(plaidService.createOAuthRequest(user, req));
    }

    @GetMapping("/import/callback")
    public ResponseEntity<PlaidDtos.PlaidImportResult> callback(
            @RequestParam(required = false) String state,
            @RequestParam(name = "public_token", required = false) String publicToken,
            @RequestParam(required = false) String institution,
            HttpServletRequest request) {
        User currentUser = (User) request.getAttribute(AuthInterceptor.ATTR_CURRENT_USER);
        return ResponseEntity.ok(plaidService.handleCallback(state, publicToken, institution, currentUser));
    }

    @GetMapping("/import")
    @RequireAuth
    public ResponseEntity<PlaidDtos.PlaidImportResult> importLatest(
            @CurrentUser User user,
            @RequestParam(required = false) Integer monthsBack,
            @RequestParam(required = false) Integer daysBack,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(plaidService.importForPeriod(user, monthsBack, daysBack, startDate, endDate));
    }
}
