package com.example.digital_wallet.service;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.*;
import com.example.digital_wallet.dao.TransactionRepository;
import com.example.digital_wallet.dao.TransactionSpecs;
import com.example.digital_wallet.dao.WalletRepository;
import com.example.digital_wallet.dto.BankMonth;
import com.example.digital_wallet.dto.BankSummary;
import com.example.digital_wallet.dto.BankTotals;
import com.example.digital_wallet.dto.CategoryTotal;
import com.example.digital_wallet.dto.ExpenseSummary;
import com.example.digital_wallet.dto.MonthTotal;
import com.example.digital_wallet.dto.PayerTotal;
import com.example.digital_wallet.dto.ReceivedSummary;
import com.example.digital_wallet.entity.Role;
import com.example.digital_wallet.entity.Transaction;
import com.example.digital_wallet.entity.TransactionTypes;
import com.example.digital_wallet.entity.User;

@Service
public class AnalyticsService {

    private final ZoneId ZONE = ZoneId.of("Asia/Kolkata");

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;


    public AnalyticsService(TransactionRepository transactionRepository, WalletRepository walletRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    public ExpenseSummary expense(User user, LocalDate from, LocalDate to, TransactionTypes type,
                                  Long categoryId, Long minAmount, Long maxAmount) {

        if (type == TransactionTypes.ADD_MONEY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "added money is not expense");
        }

        if (minAmount != null && maxAmount != null && minAmount > maxAmount) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "minimum amount cant be bigger then maximum amount");
        }


        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "FROM date cant be after TO date");
        }

        Long walletId = walletRepository.findIdByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "cant find wallet with that id"));

        Specification<Transaction> spec = TransactionSpecs.spentFrom(walletId);

        if (type != null) spec = spec.and(TransactionSpecs.hasType(type));
        if (categoryId != null) spec = spec.and(TransactionSpecs.hasCategory(categoryId));
        if (minAmount != null) spec = spec.and(TransactionSpecs.amountAtLeast(minAmount));
        if (maxAmount != null) spec = spec.and(TransactionSpecs.amountAtMost(maxAmount));
        if (from != null) spec = spec.and(TransactionSpecs.createdFrom(from.atStartOfDay(ZONE).toInstant()));
        if (to != null) spec = spec.and(TransactionSpecs.createdBefore(to.plusDays(1).atStartOfDay(ZONE).toInstant()));

        List<Transaction> list = transactionRepository.findAll(spec);

        // replacing with hashmap coz too many separete variables , and for date treemap sorts them automatically

        long total = 0;
        Map<String , Long> catTotals = new HashMap<>();
        Map<String, Long> catCounts = new HashMap<>();
        Map<YearMonth, Long> months = new TreeMap<>();

        for (Transaction t : list) {
            total += t.getAmount();
            String name = t.getCategory() == null ? "Uncategorised" : t.getCategory().getName();
            catTotals.merge(name, t.getAmount(), Long::sum);
            catCounts.merge(name, 1L, Long::sum);
            months.merge(YearMonth.from(t.getCreatedAt().atZone(ZONE)), t.getAmount(), Long::sum);
        }

        List<CategoryTotal> byCategory = catTotals.entrySet().stream()
                .map(e -> new CategoryTotal(e.getKey(), e.getValue(), catCounts.get(e.getKey())))
                .sorted(Comparator.comparingLong(CategoryTotal::total).reversed())
                .toList();
        List<MonthTotal> trend = months.entrySet().stream()
                .map(e -> new MonthTotal(e.getKey().toString(), e.getValue()))
                .toList();

        return new ExpenseSummary(total, list.size(), byCategory, trend);



    }

    public ReceivedSummary received(User merchant, LocalDate from, LocalDate to) {
        if (merchant.getRole() != Role.MERCHANT) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Merchants only");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "From date is after to date");
        }

        Long walletId = walletRepository.findIdByUserId(merchant.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));

        Specification<Transaction> spec = TransactionSpecs.receivedBy(walletId);
        if (from != null) {
            spec = spec.and(TransactionSpecs.createdFrom(from.atStartOfDay(ZONE).toInstant()));
        }
        if (to != null) {
            spec = spec.and(TransactionSpecs.createdBefore(to.plusDays(1).atStartOfDay(ZONE).toInstant()));
        }

        List<Transaction> list = transactionRepository.findAll(spec);

        long total = 0;
        Map<YearMonth, Long> months = new TreeMap<>();
        Map<String, long[]> byCat = new HashMap<>();
        Map<Long, long[]> payerTotals = new HashMap<>();
        Map<Long, String> payerNames = new HashMap<>();

        for (Transaction t : list) {
            long amount = t.getAmount();
            total += amount;
            months.merge(YearMonth.from(t.getCreatedAt().atZone(ZONE)), amount, Long::sum);

            String cat = t.getCategory() == null ? "Uncategorised" : t.getCategory().getName();
            long[] c = byCat.computeIfAbsent(cat, k -> new long[2]);
            c[0] += amount;
            c[1]++;

            User payer = t.getFromWallet().getUser();
            payerNames.putIfAbsent(payer.getId(), payer.getName());
            long[] p = payerTotals.computeIfAbsent(payer.getId(), k -> new long[2]);
            p[0] += amount;
            p[1]++;
        }

        List<MonthTotal> trend = months.entrySet().stream()
                .map(e -> new MonthTotal(e.getKey().toString(), e.getValue())).toList();
        List<CategoryTotal> byCategory = byCat.entrySet().stream()
                .map(e -> new CategoryTotal(e.getKey(), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong(CategoryTotal::total).reversed()).toList();
        List<PayerTotal> topPayers = payerTotals.entrySet().stream()
                .map(e -> new PayerTotal(payerNames.get(e.getKey()), e.getValue()[0], e.getValue()[1]))
                .sorted(Comparator.comparingLong(PayerTotal::total).reversed()).limit(5).toList();

        long average = list.isEmpty() ? 0 : Math.round((double) total / list.size());
        return new ReceivedSummary(total, list.size(), average, payerTotals.size(), trend, byCategory, topPayers);
    }


    public BankSummary bank(User manager, LocalDate from, LocalDate to, TransactionTypes type) {

        if (manager.getRole() != Role.MANAGER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Managers only");
        }
        if (type == TransactionTypes.ADD_MONEY) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Added money is not counted");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "From date is after to date");
        }

        Long bankId = manager.getBank().getId();

        Specification<Transaction> spec = TransactionSpecs.moneyMoves()
                .and(TransactionSpecs.involvingBank(bankId));

        if (type != null) {
            spec = spec.and(TransactionSpecs.hasType(type));
        }
        if (from != null) {
            spec = spec.and(TransactionSpecs.createdFrom(from.atStartOfDay(ZONE).toInstant()));
        }
        if (to != null) {
            spec = spec.and(TransactionSpecs.createdBefore(to.plusDays(1).atStartOfDay(ZONE).toInstant()));
        }

        List<Transaction> list = transactionRepository.findAll(spec);

        long inTotal = 0;
        long inCount = 0;
        long outTotal = 0;
        long outCount = 0;
        long withinTotal = 0;
        long withinCount = 0;

        Map<YearMonth, MonthBucket> months = new TreeMap<>();

        for (Transaction t : list) {
            Long fromBankId = t.getFromWallet().getUser().getBank().getId();
            Long toBankId = t.getToWallet().getUser().getBank().getId();

            boolean fromMine = bankId.equals(fromBankId);
            boolean toMine = bankId.equals(toBankId);
            long amount = t.getAmount();

            YearMonth month = YearMonth.from(t.getCreatedAt().atZone(ZONE));
            MonthBucket bucket = months.get(month);
            if (bucket == null) {
                bucket = new MonthBucket();
                months.put(month, bucket);
            }

            if (fromMine && toMine) {
                withinTotal += amount;
                withinCount++;
                bucket.within += amount;
            }
            else if (toMine) {
                inTotal += amount;
                inCount++;
                bucket.incoming += amount;
            }
            else {
                outTotal += amount;
                outCount++;
                bucket.outgoing += amount;
            }
        }

        List<BankMonth> trend = new ArrayList<>();
        for (Map.Entry<YearMonth, MonthBucket> entry : months.entrySet()) {
            MonthBucket b = entry.getValue();
            trend.add(new BankMonth(entry.getKey().toString(), b.incoming, b.outgoing, b.within));
        }

        return new BankSummary(
                manager.getBank().getName(),
                new BankTotals(inTotal, inCount),
                new BankTotals(outTotal, outCount),
                new BankTotals(withinTotal, withinCount),
                inTotal + outTotal + withinTotal,
                list.size(),
                trend
        );
    }
    // creating this instade of storing everyhing in a map , it was getting confusing
    // Map<YearMonth, long[]> months = new TreeMap<>();


    private static class MonthBucket {
        long incoming;
        long outgoing;
        long within;
    }

}
