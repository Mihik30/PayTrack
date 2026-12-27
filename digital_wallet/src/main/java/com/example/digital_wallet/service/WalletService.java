package com.example.digital_wallet.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.digital_wallet.dao.CategoryRepository;
import com.example.digital_wallet.dao.MerchantRepository;
import com.example.digital_wallet.dao.TransactionRepository;
import com.example.digital_wallet.dao.WalletRepository;
import com.example.digital_wallet.dto.PaymentRequest;
import com.example.digital_wallet.dto.TransferRequest;
import com.example.digital_wallet.dto.WalletResponse;
import com.example.digital_wallet.entity.Category;
import com.example.digital_wallet.entity.Merchant;
import com.example.digital_wallet.entity.Role;
import com.example.digital_wallet.entity.Transaction;
import com.example.digital_wallet.entity.TransactionTypes;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.entity.Wallet;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final MerchantRepository merchantRepository;

    public WalletService(WalletRepository walletRepository, TransactionRepository transactionRepository, CategoryRepository categoryRepository, MerchantRepository merchantRepository) {
        this.walletRepository = walletRepository;
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.merchantRepository = merchantRepository;
    }


    public WalletResponse getWallet(User user) {
        Wallet wallet = walletRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));
        return new WalletResponse(wallet.getBalance());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WalletResponse addMoney(User user , Long amount , String key) {

        if (user.getRole() != Role.USER)
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only users can add money");

        // lock so two similar request cant run at the same time.
        Wallet wallet = walletRepository.findByUserIdForUpdate(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "Wallet Not Found"));

        // if two request with same idempotency key
        if (transactionRepository.existsByCreatedByIdAndIdempotencyKey(user.getId(), key)) {
            return new WalletResponse(wallet.getBalance());
        }

        wallet.setBalance(wallet.getBalance() + amount);
        Transaction t = new Transaction();
        t.setType(TransactionTypes.ADD_MONEY);
        t.setToWallet(wallet);
        t.setAmount(amount);
        t.setCreatedBy(user);
        t.setIdempotencyKey(key);
        transactionRepository.save(t);

        return new WalletResponse(wallet.getBalance());
    }

//    public WalletResponse transfer(User sender , TransferRequest req , String key) {
//        Long senderWId = walletRepository.findIdByUserId(sender.getId())
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "Wallet not found"));
//
//        Long receiverWId = walletRepository.findIdByUserEmail(req.receiverEmail())
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , " Receiver Wallet not found"));
//
//
//        if (senderWId.equals(receiverWId)) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "cant send money to yourself");
//        }
//
//        Category category = categoryRepository.findById(req.category_id())
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "category not found"));
//
//
//        // lock both the wallets first ,  smaller id first to avoid deadlock
//        Long firstId = Math.min(senderWId , receiverWId);
//        Long secondId = Math.max(senderWId , receiverWId);
//
//        Wallet first = walletRepository.findByUserIdForUpdate(firstId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "wallet not found"));
//        Wallet second = walletRepository.findByUserIdForUpdate(secondId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "wallet not found"));
//
//        Wallet from , to;
//        if (first.getId().equals(senderWId)) {
//            from = first;
//            to = second;
//        }
//        else {
//            to = first;
//            from = second;
//        }
//
//        // if same key then do nothing same as above addmoney
//
//        if (transactionRepository.existsByCreatedByIdAndIdempotencyKey(sender.getId(), key)) {
//            return new WalletResponse(from.getBalance());
//        }
//
//        if (to.getUser().getRole() != Role.USER) {
//            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "ypu can only send money to a user");
//        }
//
//        if (from.getBalance() < req.amount()) {
//            throw new ResponseStatusException(HttpStatus.CONFLICT , "Insufficient balance");
//        }
//
//        from.setBalance(from.getBalance() - req.amount());
//        to.setBalance(to.getBalance() + req.amount());
//
//        Transaction t = new Transaction();
//        t.setType(TransactionTypes.TRANSFER);
//        t.setFromWallet(from);
//        t.setToWallet(to);
//        t.setAmount(req.amount());
//        t.setCreatedBy(sender);
//        t.setIdempotencyKey(key);
//        t.setCategory(category);
//        transactionRepository.save(t);
//
//        return new WalletResponse(from.getBalance());
//    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WalletResponse transfer(User sender , TransferRequest req , String key) {
        Long receiverWId = walletRepository.findIdByUserEmail(req.receiverEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "Receiver Wallet not found"));

        return move(sender , receiverWId , req.amount() , req.categoryId() , key , TransactionTypes.TRANSFER);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public WalletResponse pay(User payer , PaymentRequest req , String key) {
        Merchant merchant = merchantRepository.findById(req.merchantId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "Merchant not found"));

        Long receiverWId = walletRepository.findIdByUserId(merchant.getUser().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "Merchant wallet not found"));

        return move(payer , receiverWId , req.amount() , req.categoryId() , key , TransactionTypes.PAYMENT);
    }

    @Transactional
    public WalletResponse move(User sender , Long receiverWId , Long amount ,
                               Long categoryId , String key , TransactionTypes type) {

        if (sender.getRole() != Role.USER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN , "Only users can send or pay");
        }

        Long senderWId = walletRepository.findIdByUserId(sender.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "Wallet not found"));

        if (senderWId.equals(receiverWId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "cant send money to yourself");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "category not found"));

        // lock both the wallets first , smaller id first to avoid deadlock
        Long firstId = Math.min(senderWId , receiverWId);
        Long secondId = Math.max(senderWId , receiverWId);

        Wallet first = walletRepository.findByIdForUpdate(firstId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "wallet not found"));
        Wallet second = walletRepository.findByIdForUpdate(secondId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND , "wallet not found"));

//        Wallet first = walletRepository.findByIdForUpdate(senderWId)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "wallet not found"));
//        Wallet second = walletRepository.findByIdForUpdate(receiverWId)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "wallet not found"));

        Wallet from , to;
        if (first.getId().equals(senderWId)) {
            from = first;
            to = second;
        }
        else {
            to = first;
            from = second;
        }

        // if same key then do nothing same as above addmoney
        if (transactionRepository.existsByCreatedByIdAndIdempotencyKey(sender.getId() , key)) {
            return new WalletResponse(from.getBalance());
        }

        if (type == TransactionTypes.TRANSFER && to.getUser().getRole() != Role.USER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "you can only send money to a user");
        }

        if (type == TransactionTypes.PAYMENT && to.getUser().getRole() != Role.MERCHANT) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST , "you can only pay merchants");
        }

        if (from.getBalance() < amount) {
            throw new ResponseStatusException(HttpStatus.CONFLICT , "Insufficient balance");
        }

        from.setBalance(from.getBalance() - amount);
        to.setBalance(to.getBalance() + amount);

        Transaction t = new Transaction();
        t.setType(type);
        t.setFromWallet(from);
        t.setToWallet(to);
        t.setAmount(amount);
        t.setCreatedBy(sender);
        t.setIdempotencyKey(key);
        t.setCategory(category);
        transactionRepository.save(t);

        return new WalletResponse(from.getBalance());
    }



}
