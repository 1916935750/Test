package com.galgame.portal.controller;

import com.galgame.portal.common.ApiResponse;
import com.galgame.portal.service.CategoryService;
import com.galgame.portal.vo.CategoryVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ApiResponse<List<CategoryVO>> listCategories() {
        return ApiResponse.ok(categoryService.listCategories());
    }
}
