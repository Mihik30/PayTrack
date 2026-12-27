package com.example.digital_wallet.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.example.digital_wallet.entity.Bank;
import com.example.digital_wallet.service.BankService;

@RestController
@RequestMapping("/api/banks")
public class BankController {

    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Bank create(@Valid @RequestBody Bank b){
        return bankService.create(b);
    }

    @PutMapping("/{id}")
    public Bank update(@PathVariable Long id ,@Valid @RequestBody Bank b){
        return bankService.update(id , b);
    }

    @GetMapping("/{id}")
    public Bank getById(@PathVariable Long id ){
        return bankService.findEntity(id);
    }

    @GetMapping
    public List<Bank> getAllBanks(){
        return bankService.getAllBanks();
    }

    @DeleteMapping("/{id}")
    public void delete(Long id){
        bankService.delete(id);
    }

}
