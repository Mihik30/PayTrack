package com.example.digital_wallet.controller;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.example.digital_wallet.dao.CategoryRepository;
import com.example.digital_wallet.entity.Category;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping
    public List<Category> all() {
        return categoryRepository.findAll();
    }
}