package com.keerthana.banking_bankend.repository;

import com.keerthana.banking_bankend.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
public interface TransactionRepository  extends JpaRepository<Transaction,Long>{
}
