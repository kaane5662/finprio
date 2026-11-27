package com.finprio.controller;

import com.finprio.dto.SavingGoalDtos;
import com.finprio.model.User;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.SavingGoalService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/SavingGoal")
public class SavingGoalController {

    private final SavingGoalService savingGoalService;

    public SavingGoalController(SavingGoalService savingGoalService) {
        this.savingGoalService = savingGoalService;
    }

    @PostMapping({"", "/"})
    @RequireAuth
    public ResponseEntity<SavingGoalDtos.GoalResponse> create(
            @CurrentUser User user,
            @Valid @RequestBody SavingGoalDtos.SaveGoalRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(savingGoalService.create(user, req));
    }

    @GetMapping({"", "/"})
    @RequireAuth
    public ResponseEntity<List<SavingGoalDtos.GoalResponse>> getAll(@CurrentUser User user) {
        return ResponseEntity.ok(savingGoalService.getAll(user));
    }

    @GetMapping("/{goal_id}")
    @RequireAuth
    public ResponseEntity<SavingGoalDtos.GoalResponse> getOne(
            @CurrentUser User user,
            @PathVariable("goal_id") Long goalId) {
        return ResponseEntity.ok(savingGoalService.getOne(user, goalId));
    }

    @PutMapping("/{goal_id}")
    @RequireAuth
    public ResponseEntity<SavingGoalDtos.GoalResponse> update(
            @CurrentUser User user,
            @PathVariable("goal_id") Long goalId,
            @RequestBody SavingGoalDtos.SaveGoalRequest req) {
        return ResponseEntity.ok(savingGoalService.update(user, goalId, req));
    }

    @DeleteMapping("/{goal_id}")
    @RequireAuth
    public ResponseEntity<Map<String, String>> delete(
            @CurrentUser User user,
            @PathVariable("goal_id") Long goalId) {
        savingGoalService.delete(user, goalId);
        return ResponseEntity.ok(Collections.singletonMap("message", "Saving goal deleted."));
    }

    @GetMapping("/{goal_id}/on_track")
    @RequireAuth
    public ResponseEntity<SavingGoalDtos.GoalOnTrackResponse> onTrack(
            @CurrentUser User user,
            @PathVariable("goal_id") Long goalId) {
        return ResponseEntity.ok(savingGoalService.getOnTrackProjection(user, goalId));
    }
}
