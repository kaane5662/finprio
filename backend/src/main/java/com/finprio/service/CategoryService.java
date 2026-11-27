package com.finprio.service;

import com.finprio.dto.CategoryDtos;
import com.finprio.model.Category;
import com.finprio.model.Transaction;
import com.finprio.model.User;
import com.finprio.model.UserCategory;
import com.finprio.repository.CategoryRepository;
import com.finprio.repository.TransactionRepository;
import com.finprio.repository.UserCategoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserCategoryRepository userCategoryRepository;
    private final TransactionRepository transactionRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           UserCategoryRepository userCategoryRepository,
                           TransactionRepository transactionRepository) {
        this.categoryRepository = categoryRepository;
        this.userCategoryRepository = userCategoryRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<CategoryDtos.CategoryCatalogResponse> getAllCatalogCategories() {
        List<Category> all = categoryRepository.findAll();
        List<CategoryDtos.CategoryCatalogResponse> result = new ArrayList<CategoryDtos.CategoryCatalogResponse>();
        for (Category c : all) {
            result.add(CategoryDtos.CategoryCatalogResponse.from(c));
        }
        return result;
    }

    @Transactional
    public CategoryDtos.UserCategoryResponse createUserCategory(User user, CategoryDtos.CreateCategoryRequest req, Boolean customParam) {
        boolean isCustom = Boolean.TRUE.equals(customParam) || req.isCustom()
                || req.getCategoryId() == null || req.getCategoryId().trim().isEmpty();

        Category category;
        if (isCustom) {
            if (req.getTitle() == null || req.getTitle().trim().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required for a custom category.");
            }
            String slug = generateSlug(req.getCategoryId() != null && !req.getCategoryId().trim().isEmpty()
                    ? req.getCategoryId()
                    : req.getTitle());
            if (categoryRepository.existsByCategoryId(slug)) {
                slug = slug + "_" + user.getId() + "_" + (System.currentTimeMillis() % 10000);
            }
            category = new Category();
            category.setCategoryId(slug);
            category.setTitle(req.getTitle().trim());
            category.setLabel(req.getLabel() != null && !req.getLabel().trim().isEmpty() ? req.getLabel().trim() : "Custom");
            category.setDescription(req.getDescription() != null ? req.getDescription().trim() : "User-defined spending guard.");
            category.setIsCustom(true);
            category.setCreatedByUser(user);
            category = categoryRepository.save(category);
        } else {
            category = categoryRepository.findByCategoryId(req.getCategoryId().trim())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found: " + req.getCategoryId()));
        }

        final Category targetCategory = category;
        UserCategory uc = userCategoryRepository.findByUserIdAndCategoryId(user.getId(), targetCategory.getId())
                .orElseGet(() -> {
                    UserCategory created = new UserCategory();
                    created.setUser(user);
                    created.setCategory(targetCategory);
                    return created;
                });

        uc.setBudget(req.getBudget() != null ? req.getBudget() : 300.0);
        uc.setPercentAllocation(req.getPercentAllocation() != null ? req.getPercentAllocation() : 10.0);
        uc.setPriority(req.getPriority() != null ? req.getPriority() : 1);
        uc.setActive(req.getActive() != null ? req.getActive() : true);
        uc.setColor(req.getColor() != null && !req.getColor().trim().isEmpty() ? req.getColor().trim() : "#D4AF37");
        uc = userCategoryRepository.save(uc);

        double spend = computeCurrentMonthSpend(user.getId()).getOrDefault(targetCategory.getCategoryId(), 0.0);
        return CategoryDtos.UserCategoryResponse.from(uc, spend);
    }

    public List<CategoryDtos.UserCategoryResponse> getMyCategories(User user) {
        List<UserCategory> list = userCategoryRepository.findByUserIdOrderByPriorityAscCreatedAtDesc(user.getId());
        Map<String, Double> spendByCat = computeCurrentMonthSpend(user.getId());
        List<CategoryDtos.UserCategoryResponse> result = new ArrayList<CategoryDtos.UserCategoryResponse>();
        for (UserCategory uc : list) {
            double spend = spendByCat.getOrDefault(uc.getCategory().getCategoryId(), 0.0);
            result.add(CategoryDtos.UserCategoryResponse.from(uc, spend));
        }
        return result;
    }

    public CategoryDtos.UserCategoryResponse getMyCategory(User user, Long userCategoryId) {
        UserCategory uc = userCategoryRepository.findByIdAndUserId(userCategoryId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User category not found"));
        double spend = computeCurrentMonthSpend(user.getId()).getOrDefault(uc.getCategory().getCategoryId(), 0.0);
        return CategoryDtos.UserCategoryResponse.from(uc, spend);
    }

    @Transactional
    public CategoryDtos.UserCategoryResponse updateMyCategory(User user, Long userCategoryId, CategoryDtos.UpdateUserCategoryRequest req) {
        UserCategory uc = userCategoryRepository.findByIdAndUserId(userCategoryId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User category not found"));

        if (req.getBudget() != null) uc.setBudget(req.getBudget());
        if (req.getPercentAllocation() != null) uc.setPercentAllocation(req.getPercentAllocation());
        if (req.getPriority() != null) uc.setPriority(req.getPriority());
        if (req.getActive() != null) uc.setActive(req.getActive());
        if (req.getColor() != null && !req.getColor().trim().isEmpty()) uc.setColor(req.getColor().trim());

        if (Boolean.TRUE.equals(uc.getCategory().getIsCustom())) {
            Category cat = uc.getCategory();
            if (req.getTitle() != null && !req.getTitle().trim().isEmpty()) cat.setTitle(req.getTitle().trim());
            if (req.getLabel() != null && !req.getLabel().trim().isEmpty()) cat.setLabel(req.getLabel().trim());
            if (req.getDescription() != null) cat.setDescription(req.getDescription().trim());
            categoryRepository.save(cat);
        }

        uc = userCategoryRepository.save(uc);
        double spend = computeCurrentMonthSpend(user.getId()).getOrDefault(uc.getCategory().getCategoryId(), 0.0);
        return CategoryDtos.UserCategoryResponse.from(uc, spend);
    }

    @Transactional
    public void deleteMyCategory(User user, Long userCategoryId) {
        UserCategory uc = userCategoryRepository.findByIdAndUserId(userCategoryId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User category not found"));
        userCategoryRepository.delete(uc);
    }

    public Map<String, Double> computeCurrentMonthSpend(Long userId) {
        LocalDate now = LocalDate.now();
        LocalDate start = now.withDayOfMonth(1);
        LocalDate end = now.withDayOfMonth(now.lengthOfMonth());
        List<Transaction> txs = transactionRepository.findByUserIdAndTransactionDateBetweenOrderByTransactionDateAsc(userId, start, end);
        Map<String, Double> map = new HashMap<String, Double>();
        for (Transaction tx : txs) {
            if (tx.getCategory() != null && tx.getAmount() > 0) {
                String key = tx.getCategory().getCategoryId();
                map.put(key, Math.round((map.getOrDefault(key, 0.0) + tx.getAmount()) * 100.0) / 100.0);
            }
        }
        return map;
    }

    private String generateSlug(String input) {
        return input.trim().toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }
}
