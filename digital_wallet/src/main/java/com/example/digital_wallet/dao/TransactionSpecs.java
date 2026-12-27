package com.example.digital_wallet.dao;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import com.example.digital_wallet.entity.Transaction;
import com.example.digital_wallet.entity.TransactionTypes;

public class TransactionSpecs {

    public static Specification<Transaction> forWallet(Long walletId) {
        return (r , q , cb) -> cb.or(
                cb.equal(r.get("fromWallet").get("id"), walletId),
                cb.equal(r.get("toWallet").get("id"), walletId)
        );
    }

    public static Specification<Transaction> hasType(TransactionTypes type) {
        return (r,q,cb) -> cb.equal(r.get("type") , type);
    }

    public static Specification<Transaction> hasCategory(Long categoryId) {
        return (r,q,cb) -> cb.equal(r.get("category").get("id") , categoryId);
    }

    public static Specification<Transaction> amountAtMost(Long max) {
        return (r,q,cb) -> cb.lessThanOrEqualTo(r.<Long>get("amount") , max);
    }
    // need  <Long> here coz without that java would treat it like a object

    public static Specification<Transaction> amountAtLeast(Long min) {
        return (r,q,cb) -> cb.greaterThanOrEqualTo(r.<Long>get("amount") , min);
    }

    public static Specification<Transaction> createdFrom(Instant from) {
        return (r, q, cb) -> cb.greaterThanOrEqualTo(r.<Instant>get("createdAt"), from);
    }

    public static Specification<Transaction> createdBefore(Instant to) {
        return (r, q, cb) -> cb.lessThan(r.<Instant>get("createdAt"), to);
    }

    // so added money is excluded
    public static Specification<Transaction> spentFrom(Long walletId) {
        return (r,q,cb) -> cb.and(
                cb.equal(r.get("fromWallet").get("id") , walletId),
                r.get("type").in(TransactionTypes.TRANSFER , TransactionTypes.PAYMENT)
        );
    }

    public static Specification<Transaction> receivedBy(Long walletId) {
        return (r, q, cb) -> cb.and(
                cb.equal(r.get("toWallet").get("id"), walletId),
                cb.equal(r.get("type"), TransactionTypes.PAYMENT)
        );
    }

    //also if i remove static , in the transactionservice i will have to create new object first and then call it so


    public static Specification<Transaction> moneyMoves() {
        return (r, q, cb) -> r.get("type").in(TransactionTypes.TRANSFER, TransactionTypes.PAYMENT);
    }

    public static Specification<Transaction> involvingBank(Long bankId) {
        return (r, q, cb) -> {
            var fromBank = r.join("fromWallet").join("user").get("bank").get("id");
            var toBank = r.join("toWallet").join("user").get("bank").get("id");
            return cb.or(cb.equal(fromBank, bankId), cb.equal(toBank, bankId));
        };
    }





}
