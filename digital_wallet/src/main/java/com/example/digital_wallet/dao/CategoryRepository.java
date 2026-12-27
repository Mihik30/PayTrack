package com.example.digital_wallet.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.digital_wallet.entity.Category;

public interface CategoryRepository extends JpaRepository<Category , Long> {


}
