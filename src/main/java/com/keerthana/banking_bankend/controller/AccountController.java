package com.keerthana.banking_bankend.controller;

import com.keerthana.banking_bankend.dto.AccountRequest;
import com.keerthana.banking_bankend.dto.TransferRequest;
import com.keerthana.banking_bankend.entity.Account;
import com.keerthana.banking_bankend.service.AccountService;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
@RestController
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService accountService;

    public AccountController(AccountService accountService){
        this.accountService=accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody AccountRequest request){

        Account account=new Account(
                request.getAccountHolderName(),
                request.getAccountNumber(),
                request.getBalance()
        );
        Account savedAccount=accountService.createAccount(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAccount);

    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        return ResponseEntity.of(
                accountService.getAccountById(id)
        );
    }
    @GetMapping
    public List<Account> getAllAccounts(){
        return accountService.getAllAccounts();
    }

    @PutMapping("/{id}")
    public Account updateAccount(
            @PathVariable Long id,
            @RequestBody AccountRequest request
    ){
        return accountService.updateAccount(id,request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id){
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<Account> getAccountByNumber(
            @PathVariable String accountNumber
    ){
        Optional<Account> account=
                accountService.getAccountByNumber((accountNumber));
        return ResponseEntity.of(account);
    }

    @GetMapping("/balance-greater-than/{amount}")
    public ResponseEntity<List<Account>> getAccountByBalance(
            @PathVariable BigDecimal amount
            ){
        List<Account> accounts=
                accountService.getAccountsWithBalanceGreaterThan(amount);
        return ResponseEntity.ok(accounts);


    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transferMoney(
            @Valid @RequestBody TransferRequest request
            ){
        accountService.transferMoney(
                request.getSenderId(),
                request.getReceiverId(),
                request.getAmount()
        );
        return ResponseEntity.ok("Transfer Successfull");
    }

    @GetMapping("/page")

    public ResponseEntity<Page<Account>> getAccounts(
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required=false) BigDecimal minimumBalance
    ){
        return ResponseEntity.ok(
                accountService.getAccounts(page,size,sortBy, direction, minimumBalance
                )
                );

    }

//    @GetMapping("/sorted")
//    public ResponseEntity<List<Account>> getSortedAccount(){
//        return ResponseEntity.ok(
//                accountService.getAccountSortedByBalance()
//        );
//    }
}

