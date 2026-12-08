package com.keerthana.banking_bankend.repository;

import com.keerthana.banking_bankend.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.math.BigDecimal;
import java.util.List;
import  java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.math.BigDecimal;
public interface AccountRepository extends JpaRepository<Account,Long> {
    Optional<Account> findByAccountNumber(String accountNumber);

    List<Account> findByBalanceGreaterThan(BigDecimal amount);

    Page<Account> findByBalanceGreaterThanEqual(
            BigDecimal minimumBalance,
            Pageable pageable
    );
}
