package com.finprio.controller;

import com.finprio.dto.CategoryDtos;
import com.finprio.model.User;
import com.finprio.security.CurrentUser;
import com.finprio.security.RequireAuth;
import com.finprio.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/Category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/create")
    @RequireAuth
    public ResponseEntity<CategoryDtos.UserCategoryResponse> create(
            @CurrentUser User user,
            @RequestParam(required = false) Boolean custom,
            @RequestBody CategoryDtos.CreateCategoryRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.createUserCategory(user, req, custom));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<CategoryDtos.CategoryCatalogResponse>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCatalogCategories());
    }

    @GetMapping("/my-categories")
    @RequireAuth
    public ResponseEntity<List<CategoryDtos.UserCategoryResponse>> getMyCategories(@CurrentUser User user) {
        return ResponseEntity.ok(categoryService.getMyCategories(user));
    }

    @GetMapping("/my-categories/{user_category_id}")
    @RequireAuth
    public ResponseEntity<CategoryDtos.UserCategoryResponse> getMyCategory(
            @CurrentUser User user,
            @PathVariable("user_category_id") Long userCategoryId) {
        return ResponseEntity.ok(categoryService.getMyCategory(user, userCategoryId));
    }

    @PutMapping("/my-categories/{user_category_id}")
    @RequireAuth
    public ResponseEntity<CategoryDtos.UserCategoryResponse> updateMyCategory(
            @CurrentUser User user,
            @PathVariable("user_category_id") Long userCategoryId,
            @RequestBody CategoryDtos.UpdateUserCategoryRequest req) {
        return ResponseEntity.ok(categoryService.updateMyCategory(user, userCategoryId, req));
    }

    @DeleteMapping("/my-categories/{user_category_id}")
    @RequireAuth
    public ResponseEntity<Map<String, String>> deleteMyCategory(
            @CurrentUser User user,
            @PathVariable("user_category_id") Long userCategoryId) {
        categoryService.deleteMyCategory(user, userCategoryId);
        return ResponseEntity.ok(Collections.singletonMap("message", "Category removed."));
    }
}
