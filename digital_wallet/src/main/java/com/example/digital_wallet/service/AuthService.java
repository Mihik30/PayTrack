package com.example.digital_wallet.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.example.digital_wallet.dao.BankRepository;
import com.example.digital_wallet.dao.MerchantRepository;
import com.example.digital_wallet.dao.UserRepository;
import com.example.digital_wallet.dao.WalletRepository;
import com.example.digital_wallet.dto.LoginRequest;
import com.example.digital_wallet.dto.LoginResponse;
import com.example.digital_wallet.dto.RegisterRequest;
import com.example.digital_wallet.entity.Bank;
import com.example.digital_wallet.entity.Merchant;
import com.example.digital_wallet.entity.Role;
import com.example.digital_wallet.entity.User;
import com.example.digital_wallet.entity.Wallet;

@Service
@Transactional
public class AuthService {
    private final UserRepository userRepository;
    private final WalletRepository walletRepository;
    private final BankRepository bankRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MerchantRepository merchantRepository;


    public AuthService(UserRepository userRepository, WalletRepository walletRepository, BankRepository bankRepository, PasswordEncoder passwordEncoder, JwtService jwtService, MerchantRepository merchantRepository) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.bankRepository = bankRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.merchantRepository = merchantRepository;
    }

    public void register(RegisterRequest req) {

        if (req.role() == Role.MERCHANT
                && (req.businessName() == null || req.businessName().isBlank()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Business name is required for merchants");

        if (userRepository.existsByEmail(req.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT , "Email Already Used");
        }

        Bank bank = bankRepository.getBankById(req.bankId());

        User user =  new User(req.name(), req.email(), passwordEncoder.encode(req.password()), req.role(), bank);
        userRepository.save(user);
        walletRepository.save(new Wallet(user, 0L));

        if (req.role() == Role.MERCHANT) {
            merchantRepository.save(new Merchant(user, req.businessName().trim()));
        }

    }

    public LoginResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        return new LoginResponse(jwtService.generateToken(user.getId()), user.getName(), user.getRole());
    }



}
