package com.example.digital_wallet.dao;

import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;

import java.util.List;
import com.example.digital_wallet.entity.Bank;

@Repository
public class BankRepository {

    private final EntityManager entityManager;


    public BankRepository(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    public Bank save(Bank b){
        if (b.getId() == null){
            entityManager.persist(b);
            return b;
        }

        return entityManager.merge(b);
    }

    public Bank getBankById(Long id){
        return entityManager.find(Bank.class , id);
    }

    public List<Bank> getAllBanks() {
        return entityManager.createQuery("select b from Bank b order by b.id asc " , Bank.class)
                .getResultList();
    }

    public void delete(Bank b){
        entityManager.remove(b);
    }


}
