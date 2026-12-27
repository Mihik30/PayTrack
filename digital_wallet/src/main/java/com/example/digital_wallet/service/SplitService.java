package com.example.digital_wallet.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import com.example.digital_wallet.dao.BillSplitRepository;
import com.example.digital_wallet.dao.CategoryRepository;
import com.example.digital_wallet.dao.SplitShareRepository;
import com.example.digital_wallet.dao.TransactionRepository;
import com.example.digital_wallet.dao.UserRepository;
import com.example.digital_wallet.dao.WalletRepository;
import com.example.digital_wallet.dto.CreateSplitRequest;
import com.example.digital_wallet.dto.OwedShareResponse;
import com.example.digital_wallet.dto.ShareResponse;
import com.example.digital_wallet.dto.SplitOverview;
import com.example.digital_wallet.dto.SplitResponse;
import com.example.digital_wallet.dto.WalletResponse;
import com.example.digital_wallet.entity.BillSplit;
import com.example.digital_wallet.entity.Category;
import com.example.digital_wallet.entity.Role;
import com.example.digital_wallet.entity.ShareStatus;
import com.example.digital_wallet.entity.SplitShare;
import com.example.digital_wallet.entity.Transaction;
import com.example.digital_wallet.entity.TransactionTypes;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.entity.Wallet;

@Service
public class SplitService {

    private final BillSplitRepository splitRepository;
    private final SplitShareRepository shareRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final WalletService walletService;

    public SplitService(BillSplitRepository splitRepository, SplitShareRepository shareRepository,
                        UserRepository userRepository, CategoryRepository categoryRepository,
                        WalletRepository walletRepository, TransactionRepository transactionRepository,
                        WalletService walletService) {
        this.splitRepository = splitRepository;
        this.shareRepository = shareRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.walletService = walletService;
    }

    private ResponseStatusException bad(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    @Transactional
    public SplitResponse create(User creator, CreateSplitRequest req) {
        if (creator.getRole() != Role.USER)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only users can split bills");

        Category category = categoryRepository.findById(req.categoryId())
                .orElseThrow(() -> bad("Invalid category"));

        // rejecting non users
        List<User> friends = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (String raw : req.emails()) {
            String email = raw.trim().toLowerCase();
            User friend = userRepository.findByEmail(email)
                    .orElseThrow(() -> bad("No user with email " + email));
            if (friend.getId().equals(creator.getId())) throw bad("You cannot add yourself");
            if (friend.getRole() != Role.USER) throw bad("Only users can share a bill: " + email);
            if (!seen.add(friend.getId())) throw bad("Duplicate email: " + email);
            friends.add(friend);
        }


        int people = friends.size() + 1;
        if (req.totalAmount() < people) throw bad("Total must be at least " + people);
        long base = req.totalAmount() / people;
        long remainder = req.totalAmount() % people;

        BillSplit split = splitRepository.save(
                new BillSplit(creator, req.title().trim(), req.totalAmount(), category));

        List<SplitShare> shares = new ArrayList<>();
        for (int i = 0; i < friends.size(); i++) {
            long amount = base + (i < remainder ? 1 : 0);
            shares.add(new SplitShare(split, friends.get(i), amount));
        }
        shareRepository.saveAll(shares);
        return toResponse(split, shares);
    }

    @Transactional(readOnly = true)
    public SplitOverview overview(User user) {
        List<BillSplit> mine = splitRepository.findByUserIdOrdered(user.getId());

        Map<Long, List<SplitShare>> sharesBySplit = new HashMap<>();
        if (!mine.isEmpty()) {
            List<Long> ids = mine.stream().map(BillSplit::getId).toList();
            sharesBySplit = shareRepository.findBySplitIdIn(ids).stream()
                    .collect(Collectors.groupingBy(s -> s.getSplit().getId()));
        }
        Map<Long, List<SplitShare>> grouped = sharesBySplit;

        List<SplitResponse> created = mine.stream()
                .map(s -> toResponse(s, grouped.getOrDefault(s.getId(), List.of())))
                .toList();

        List<OwedShareResponse> owed = shareRepository.findByUserIdOrderByIdDesc(user.getId()).stream()
                .map(s -> new OwedShareResponse(s.getId(), s.getSplit().getTitle(),
                        s.getSplit().getCreatedBy().getName(), s.getSplit().getCategory().getName(),
                        s.getAmount(), s.getStatus().name(), s.getSplit().getCreatedAt()))
                .toList();

        return new SplitOverview(created, owed);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WalletResponse pay(User payer, Long shareId, String key) {
        // lock first same as transactions
        SplitShare share = shareRepository.findByIdForUpdate(shareId)
                .filter(s -> s.getUser().getId().equals(payer.getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Share not found"));

        boolean keyUsed = transactionRepository.existsByCreatedByIdAndIdempotencyKey(payer.getId(), key);

        if (share.getStatus() == ShareStatus.PAID) {
            if (keyUsed) return walletService.getWallet(payer);
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This share is already paid");
        }
        if (keyUsed)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This key was already used for another request");


        BillSplit split = share.getSplit();
        Long creatorWalletId = walletRepository.findIdByUserId(split.getCreatedBy().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));

        WalletResponse result = walletService.move(payer, creatorWalletId, share.getAmount(),
                split.getCategory().getId(), key, TransactionTypes.TRANSFER);


        Transaction tx = transactionRepository
                .findByCreatedBy_IdAndIdempotencyKey(payer.getId(), key).orElseThrow();
        share.setStatus(ShareStatus.PAID);
        share.setPaidAt(Instant.now());
        share.setTransaction(tx);

        return result;
    }

    private SplitResponse toResponse(BillSplit split, List<SplitShare> shares) {

        long collected = shares.stream()
                .filter(s -> s.getStatus() == ShareStatus.PAID)
                .mapToLong(SplitShare::getAmount).sum();

        List<ShareResponse> shareList = shares.stream()
                .map(s -> new ShareResponse(s.getId(), s.getUser().getName(), s.getUser().getEmail(),
                        s.getAmount(), s.getStatus().name()))
                .toList();


        return new SplitResponse(split.getId(), split.getTitle(), split.getTotalAmount(),
                split.getCategory().getName(), split.getCreatedAt(), collected, shareList);
    }
}