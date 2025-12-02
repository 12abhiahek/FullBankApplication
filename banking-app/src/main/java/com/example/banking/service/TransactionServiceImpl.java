package com.example.banking.service;

import com.example.banking.dto.DepositWithdrawRequest;
import com.example.banking.dto.TransactionResponse;
import com.example.banking.dto.TransferRequest;
import com.example.banking.entity.Account;
import com.example.banking.entity.Transaction;
import com.example.banking.entity.User;
import com.example.banking.exception.InsufficientBalanceException;
import com.example.banking.exception.ResourceNotFoundException;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.TransactionRepository;
import com.example.banking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Override
    public TransactionResponse deposit(DepositWithdrawRequest request, String userEmail) {
        Account account = getOwnedAccount(request.getAccountId(), userEmail);
        BigDecimal newBalance = account.getBalance().add(request.getAmount());
        account.setBalance(newBalance);

        Transaction tx = Transaction.builder()
                .account(account)
                .type("DEPOSIT")
                .amount(request.getAmount())
                .timestamp(LocalDateTime.now())
                .description("Deposit")
                .build();

        transactionRepository.save(tx);
        accountRepository.save(account);

        return mapToResponse(tx);
    }

    @Override
    public TransactionResponse withdraw(DepositWithdrawRequest request, String userEmail) {
        Account account = getOwnedAccount(request.getAccountId(), userEmail);

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        BigDecimal newBalance = account.getBalance().subtract(request.getAmount());
        account.setBalance(newBalance);

        Transaction tx = Transaction.builder()
                .account(account)
                .type("WITHDRAW")
                .amount(request.getAmount())
                .timestamp(LocalDateTime.now())
                .description("Withdraw")
                .build();

        transactionRepository.save(tx);
        accountRepository.save(account);

        return mapToResponse(tx);
    }

    @Override
    public void transfer(TransferRequest request, String userEmail) {
        Account from = getOwnedAccount(request.getFromAccountId(), userEmail);
        Account to = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));

        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));

        Transaction outTx = Transaction.builder()
                .account(from)
                .type("TRANSFER_OUT")
                .amount(request.getAmount())
                .timestamp(LocalDateTime.now())
                .description("Transfer to account " + to.getAccountNumber())
                .build();

        Transaction inTx = Transaction.builder()
                .account(to)
                .type("TRANSFER_IN")
                .amount(request.getAmount())
                .timestamp(LocalDateTime.now())
                .description("Transfer from account " + from.getAccountNumber())
                .build();

        transactionRepository.save(outTx);
        transactionRepository.save(inTx);
        accountRepository.save(from);
        accountRepository.save(to);
    }

    @Override
    public List<TransactionResponse> getTransactionsForAccount(Long accountId, String userEmail) {
        Account account = getOwnedAccount(accountId, userEmail);
        return transactionRepository.findByAccountIdOrderByTimestampDesc(account.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Account getOwnedAccount(Long accountId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (!account.getOwner().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Account not found for this user");
        }
        return account;
    }

    private TransactionResponse mapToResponse(Transaction tx) {
        return TransactionResponse.builder()
                .id(tx.getId())
                .type(tx.getType())
                .amount(tx.getAmount())
                .timestamp(tx.getTimestamp())
                .description(tx.getDescription())
                .build();
    }
}
