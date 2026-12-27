package com.example.digital_wallet.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import com.example.digital_wallet.dao.TransactionRepository;
import com.example.digital_wallet.dao.TransactionSpecs;
import com.example.digital_wallet.dao.WalletRepository;
import com.example.digital_wallet.dto.PageResponse;
import com.example.digital_wallet.dto.TransactionResponse;
import com.example.digital_wallet.entity.Transaction;
import com.example.digital_wallet.entity.TransactionTypes;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.entity.Wallet;

@Service
public class TransactionService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private static final DateTimeFormatter CSV_DATE =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZONE);

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    public TransactionService(TransactionRepository transactionRepository, WalletRepository walletRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
    }

    public PageResponse<TransactionResponse> search(User user, LocalDate from, LocalDate to,
                                                    TransactionTypes type, Long categoryId, Long minAmount, Long maxAmount,
                                                    int page, int size) {
        checkFilters(from, to, minAmount, maxAmount);

        Long walletId = walletRepository.findIdByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));

        Specification<Transaction> spec = buildSpec(walletId, from, to, type, categoryId, minAmount, maxAmount);

        int safeSize = Math.min(Math.max(size, 1), 100);

        Pageable pageable = PageRequest.of(Math.max(page, 0), safeSize,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));

        Page<Transaction> result = transactionRepository.findAll(spec, pageable);

        return new PageResponse<>(
                result.getContent().stream().map(t -> toResponse(t, walletId)).toList(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
    }

    public String exportCsv(User user, LocalDate from, LocalDate to, TransactionTypes type,
                            Long categoryId, Long minAmount, Long maxAmount) {
        checkFilters(from, to, minAmount, maxAmount);

        Long walletId = walletRepository.findIdByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));

        Pageable pageable = PageRequest.of(0, 10_000,
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        // this is a hard cap to prevent OOm error (out of memory)

        List<Transaction> transactions = transactionRepository
                .findAll(buildSpec(walletId, from, to, type, categoryId, minAmount, maxAmount), pageable)
                .getContent();

        StringBuilder csv = new StringBuilder("Date,Type,Direction,With,Category,Amount\n");


        for (Transaction transaction : transactions) {
            TransactionResponse response = toResponse(transaction, walletId);
            csv.append(csv(CSV_DATE.format(response.createdAt()))).append(',')
                    .append(csv(response.type().name())).append(',')
                    .append(csv(response.direction())).append(',')
                    .append(csv(response.counterparty())).append(',')
                    .append(csv(response.category())).append(',')
                    .append(response.amount()).append('\n');
        }

        return csv.toString();
    }

    private void checkFilters(LocalDate from, LocalDate to, Long minAmount, Long maxAmount) {
        if (minAmount != null && maxAmount != null && minAmount > maxAmount)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Minimum amount is above maximum");
        if (from != null && to != null && from.isAfter(to))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "From date is after to date");
    }

    private Specification<Transaction> buildSpec(Long walletId, LocalDate from, LocalDate to,
                                                  TransactionTypes type, Long categoryId,
                                                  Long minAmount, Long maxAmount) {
        Specification<Transaction> spec = TransactionSpecs.forWallet(walletId);
        if (type != null) spec = spec.and(TransactionSpecs.hasType(type));
        if (categoryId != null) spec = spec.and(TransactionSpecs.hasCategory(categoryId));
        if (minAmount != null) spec = spec.and(TransactionSpecs.amountAtLeast(minAmount));
        if (maxAmount != null) spec = spec.and(TransactionSpecs.amountAtMost(maxAmount));
        if (from != null) spec = spec.and(TransactionSpecs.createdFrom(from.atStartOfDay(ZONE).toInstant()));
        if (to != null) spec = spec.and(TransactionSpecs.createdBefore(to.plusDays(1).atStartOfDay(ZONE).toInstant())); // added 1 so 'to' is included
        return spec;
    }

    private static String csv(String value) {
        if (value == null) return "";

        String escaped = value;
        if (!escaped.isEmpty() && "=+-@".indexOf(escaped.charAt(0)) >= 0)
            escaped = "'" + escaped;
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r"))
            escaped = "\"" + escaped.replace("\"", "\"\"") + "\"";
        // warping quotes so excel wont run it
        return escaped;
    }

    private TransactionResponse toResponse(Transaction t, Long myWalletId) {
        boolean incoming = t.getToWallet().getId().equals(myWalletId);
        String counterparty;
        if (t.getFromWallet() == null) counterparty = "Added money";
        else if (incoming) counterparty = t.getFromWallet().getUser().getName();
        else counterparty = t.getToWallet().getUser().getName();

        return new TransactionResponse(t.getId(), t.getType(), incoming ? "IN" : "OUT",
                counterparty, t.getCategory() == null ? null : t.getCategory().getName(),
                t.getAmount(), t.getCreatedAt());
    }

}
