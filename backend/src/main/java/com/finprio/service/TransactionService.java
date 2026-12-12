package com.finprio.service;

import com.finprio.dto.TransactionDtos;
import com.finprio.model.Category;
import com.finprio.model.Transaction;
import com.finprio.model.User;
import com.finprio.model.UserCategory;
import com.finprio.repository.CategoryRepository;
import com.finprio.repository.TransactionRepository;
import com.finprio.repository.UserCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserCategoryRepository userCategoryRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              CategoryRepository categoryRepository,
                              UserCategoryRepository userCategoryRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userCategoryRepository = userCategoryRepository;
    }

    public TransactionDtos.PagedTransactionsResponse search(
            User user,
            String q,
            String categoryId,
            LocalDate startDate,
            LocalDate endDate,
            Double minAmount,
            Double maxAmount,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String safeSortField = ("amount".equalsIgnoreCase(sortBy) || "merchant".equalsIgnoreCase(sortBy))
                ? sortBy.toLowerCase()
                : "transactionDate";
        Pageable pageable = PageRequest.of(Math.max(0, page), Math.min(100, Math.max(1, size)), Sort.by(direction, safeSortField));

        Page<Transaction> result = transactionRepository.searchTransactions(
                user.getId(),
                q != null ? q.trim() : null,
                categoryId != null ? categoryId.trim() : null,
                startDate,
                endDate,
                minAmount,
                maxAmount,
                pageable
        );

        List<TransactionDtos.TransactionResponse> items = new ArrayList<TransactionDtos.TransactionResponse>();
        for (Transaction t : result.getContent()) {
            items.add(TransactionDtos.TransactionResponse.from(t));
        }

        return new TransactionDtos.PagedTransactionsResponse(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional
    public TransactionDtos.TransactionResponse create(User user, TransactionDtos.CreateTransactionRequest req) {
        Transaction t = new Transaction();
        t.setUser(user);
        t.setAmount(req.getAmount());
        t.setMerchant(req.getMerchant().trim());
        t.setDescription(req.getDescription());
        t.setTransactionDate(req.getTransactionDate() != null ? req.getTransactionDate() : LocalDate.now());
        t.setIsFixedExpense(Boolean.TRUE.equals(req.getIsFixedExpense()));

        if (req.getCategoryId() != null && !req.getCategoryId().trim().isEmpty()) {
            Category cat = categoryRepository.findByCategoryId(req.getCategoryId().trim())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
            t.setCategory(cat);
            UserCategory uc = userCategoryRepository.findByUserIdAndCategoryId(user.getId(), cat.getId()).orElse(null);
            t.setUserCategory(uc);
        }

        return TransactionDtos.TransactionResponse.from(transactionRepository.save(t));
    }

    @Transactional
    public TransactionDtos.TransactionResponse updateCategory(User user, Long id,
                                                              TransactionDtos.UpdateTransactionCategoryRequest req) {
        Transaction t = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));

        String categoryId = req.getCategoryId() != null ? req.getCategoryId().trim() : "";
        if (categoryId.isEmpty() || "uncategorized".equalsIgnoreCase(categoryId)) {
            t.setCategory(null);
            t.setUserCategory(null);
        } else {
            Category cat = categoryRepository.findByCategoryId(categoryId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
            boolean someoneElsesCustom = Boolean.TRUE.equals(cat.getIsCustom())
                    && cat.getCreatedByUser() != null
                    && !cat.getCreatedByUser().getId().equals(user.getId());
            if (someoneElsesCustom) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
            }
            t.setCategory(cat);
            t.setUserCategory(userCategoryRepository.findByUserIdAndCategoryId(user.getId(), cat.getId()).orElse(null));
        }
        return TransactionDtos.TransactionResponse.from(transactionRepository.save(t));
    }

    @Transactional
    public void delete(User user, Long id) {
        Transaction t = transactionRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found"));
        transactionRepository.delete(t);
    }
}
