package com.example.digital_wallet.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "split_shares")
public class SplitShare {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "split_id")
    private BillSplit split;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Long amount;

    @Enumerated(EnumType.STRING)
    private ShareStatus status = ShareStatus.PENDING;

    private Instant paidAt;

    @ManyToOne
    @JoinColumn(name = "transaction_id")
    private Transaction transaction;

    public SplitShare() {}

    public SplitShare(BillSplit split, User user, Long amount) {
        this.split = split;
        this.user = user;
        this.amount = amount;
    }

    public Long getId() { return id; }
    public BillSplit getSplit() { return split; }
    public User getUser() { return user; }
    public Long getAmount() { return amount; }
    public ShareStatus getStatus() { return status; }
    public void setStatus(ShareStatus status) { this.status = status; }
    public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
    public void setTransaction(Transaction transaction) { this.transaction = transaction; }
}