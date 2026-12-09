
package com.keerthana.banking_bankend.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

//Adding change since experimenting on branch
@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 //Hey last commit
    @ManyToOne
    @JoinColumn(name = "from_account_id", nullable = false)
    private Account fromAccount;

    @ManyToOne
    @JoinColumn(name = "to_account_id", nullable = false)
    private Account toAccount;

    @Column(nullable = false)
    private BigDecimal amount;

    public Transaction() {
    }

    public Long getId() {
        return id;
    }

    public Account getFromAccount() {
        return fromAccount;
    }

    public void setFromAccount(Account sender) {
        this.fromAccount = sender;
    }

    public Account getToAccount() {
        return toAccount;
    }

    public void setToAccount(Account receiver) {
        this.toAccount = receiver;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
