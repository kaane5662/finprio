package com.finprio.service;

import com.finprio.dto.FinanceDtos;
import com.finprio.dto.PlaidDtos;
import com.finprio.model.BankAccount;
import com.finprio.model.User;
import com.finprio.repository.BankAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
public class AccountService {

    private final BankAccountRepository bankAccountRepository;
    private final PlaidService plaidService;

    public AccountService(BankAccountRepository bankAccountRepository, PlaidService plaidService) {
        this.bankAccountRepository = bankAccountRepository;
        this.plaidService = plaidService;
    }

    public List<FinanceDtos.BankAccountResponse> listAccounts(User user) {
        List<BankAccount> list = bankAccountRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
        List<FinanceDtos.BankAccountResponse> out = new ArrayList<FinanceDtos.BankAccountResponse>();
        for (BankAccount ba : list) {
            out.add(FinanceDtos.BankAccountResponse.from(ba));
        }
        return out;
    }

    public PlaidDtos.PlaidAuthResponse getOAuthUrl(User user, PlaidDtos.PlaidAuthRequest req) {
        return plaidService.createOAuthRequest(user, req);
    }

    @Transactional
    public PlaidDtos.PlaidImportResult connectCallback(String state, String publicToken, String institutionName, User user) {
        return plaidService.handleCallback(state, publicToken, institutionName, user);
    }

    @Transactional
    public void removeAccount(User user, Long accountId) {
        BankAccount account = bankAccountRepository.findByIdAndUserId(accountId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bank account not found"));
        bankAccountRepository.delete(account);
    }
}
