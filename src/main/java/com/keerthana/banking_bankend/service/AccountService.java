

package com.keerthana.banking_bankend.service;


import com.keerthana.banking_bankend.entity.Account;
import com.keerthana.banking_bankend.repository.AccountRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import com.keerthana.banking_bankend.dto.AccountRequest;
import org.springframework.data.domain.Sort;

//import java.awt.print.Pageable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import com.keerthana.banking_bankend.entity.Transaction;
import com.keerthana.banking_bankend.repository.TransactionRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    // Constructor Injection
    public AccountService(AccountRepository accountRepository, TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository=transactionRepository;
    }

    public Account createAccount(Account account) {

        // 1. Validate customer name
        if (account.getAccountHolderName() == null ||
                account.getAccountHolderName().isBlank()) {
            throw new IllegalArgumentException("Account holder name is required");
        }

        // 2. Validate account number
        if (account.getAccountNumber() == null ||
                account.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number is required");
        }

        // 3. Validate opening balance
        if (account.getBalance() == null ||
                account.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }

        // 4. Save account
        return accountRepository.save(account);
    }

  //GET Method
    public List<Account> getAllAccounts(){
        return accountRepository.findAll();
    }

    public Optional<Account> getAccountById(Long id){
        return accountRepository.findById(id);
    }

    //PUT Method




// Inside AccountService

    public Account updateAccount(Long id, AccountRequest request) {

        Account account = accountRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Account not found"));

        if (request.getAccountHolderName() == null ||
                request.getAccountHolderName().isBlank()) {
            throw new IllegalArgumentException("Account holder name is required");
        }

        if (request.getAccountNumber() == null ||
                request.getAccountNumber().isBlank()) {
            throw new IllegalArgumentException("Account number is required");
        }

        if (request.getBalance() == null ||
                request.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }

        account.setAccountHolderName(request.getAccountHolderName());
        account.setAccountNumber(request.getAccountNumber());
        account.setBalance(request.getBalance());

        return accountRepository.save(account);
    }


    //DELETE method

    public void deleteAccount(Long id){
        Account account=accountRepository.findById(id)
                .orElseThrow(()->
                        new IllegalArgumentException("Account not found"));

        accountRepository.delete(account);
    }

    public Optional<Account> getAccountByNumber(String accountNumber){
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Account> getAccountsWithBalanceGreaterThan(
            BigDecimal amount
    ){
        return accountRepository.findByBalanceGreaterThan(amount);
    }

    @Transactional
    public void transferMoney(
            Long senderId,
            Long receiverId,
            BigDecimal amount) {

        // 1. Validate account IDs
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException("Account IDs are required");
        }

        // 2. Prevent self-transfer
        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same"
            );
        }

        // 3. Validate transfer amount
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid transfer amount");
        }

        // 4. Find sender
        Account sender = accountRepository.findById(senderId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Sender not found"));

        // 5. Find receiver
        Account receiver = accountRepository.findById(receiverId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Receiver not found"));

        // 6. Validate balances
        if (sender.getBalance() == null ||
                receiver.getBalance() == null) {
            throw new IllegalArgumentException("Account balance is unavailable");
        }

        // 7. Check sufficient balance
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        // 8. Deduct from sender
        sender.setBalance(sender.getBalance().subtract(amount));

        // 9. Credit receiver
        receiver.setBalance(receiver.getBalance().add(amount));


        // 10. Create transaction record
        Transaction transaction = new Transaction();

        transaction.setFromAccount(sender);
        transaction.setToAccount(receiver);
        transaction.setAmount(amount);


        // 11. Save transaction
        transactionRepository.save(transaction);
    }

//    public Page<Account> getAccounts(int page, int size){
//        Pageable pageable= PageRequest.of(page,size);
//        return accountRepository.findAll(pageable);
//    }
//
//    public List<Account> getAccountSortedByBalance(){
//        return accountRepository.findAll(
//                Sort.by(Sort.Direction.ASC,"balance")
//        );
//    }

    public Page<Account> getAccounts(
            int page,
            int size,
            String sortBy,
            String direction,
            BigDecimal minimumBalance
    ){
        if(page<0|| size<1|| size>100){
            throw new IllegalArgumentException("Invalid pagination values");
        }

        if (!List.of("id", "accountHolderName", "accountNumber", "balance").contains(sortBy)) {

            throw new IllegalArgumentException("Invalid Sort field");
        }
        Sort.Direction sortDirection =
                Sort.Direction.fromString(direction);

        Sort sort = Sort.by(sortDirection, sortBy)
                .and(Sort.by(Sort.Direction.ASC, "id"));
        Pageable pageable = PageRequest.of(page, size, sort);

        if (minimumBalance == null) {
            return accountRepository.findAll(pageable);
        }

        return accountRepository.findByBalanceGreaterThanEqual(
                minimumBalance, pageable
        );
    }

}
