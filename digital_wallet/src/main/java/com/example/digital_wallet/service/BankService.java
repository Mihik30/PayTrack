package com.example.digital_wallet.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import com.example.digital_wallet.dao.BankRepository;
import com.example.digital_wallet.entity.Bank;

@Service
@Transactional
public class BankService {

    private final BankRepository bankRepository;


    public BankService(BankRepository bankRepository) {
        this.bankRepository = bankRepository;
    }

    public Bank create(Bank b){
        return bankRepository.save(b);
    }

    public Bank findEntity(Long id){
        Bank bank = bankRepository.getBankById(id);
        if (bank == null) {
            throw new RuntimeException("Bank not found with id: " + id);
        }
        return bank;
    }

    public Bank update(Long id , Bank bank){
        Bank existing = findEntity(id);
        existing.setName(bank.getName());

        return bankRepository.save(existing);
    }

    public void delete(Long id){
        Bank existing = findEntity(id);
        bankRepository.delete(existing);
    }

    public List<Bank> getAllBanks() {
        return bankRepository.getAllBanks();
    }


}
