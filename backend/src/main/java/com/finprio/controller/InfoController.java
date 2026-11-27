package com.finprio.controller;

import com.finprio.dto.InfoDtos;
import com.finprio.model.User;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.InfoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/Info")
public class InfoController {

    private final InfoService infoService;

    public InfoController(InfoService infoService) {
        this.infoService = infoService;
    }

    @GetMapping({"", "/"})
    @RequireAuth
    public ResponseEntity<InfoDtos.OverviewResponse> getOverview(@CurrentUser User user) {
        return ResponseEntity.ok(infoService.getOverview(user));
    }

    @GetMapping("/Cash-flow")
    @RequireAuth
    public ResponseEntity<InfoDtos.CashFlowResponse> getCashFlow(@CurrentUser User user) {
        return ResponseEntity.ok(infoService.getCashFlow(user));
    }

    @GetMapping("/Categories")
    @RequireAuth
    public ResponseEntity<InfoDtos.CategoriesInfoResponse> getCategoriesInfo(@CurrentUser User user) {
        return ResponseEntity.ok(infoService.getCategoriesInfo(user));
    }

    @GetMapping("/spending")
    @RequireAuth
    public ResponseEntity<InfoDtos.SpendingTimeSeriesResponse> getSpending(@CurrentUser User user) {
        return ResponseEntity.ok(infoService.getSpendingTimeSeries(user));
    }
}
