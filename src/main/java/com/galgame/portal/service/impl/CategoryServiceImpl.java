package com.galgame.portal.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.galgame.portal.entity.Category;
import com.galgame.portal.mapper.CategoryMapper;
import com.galgame.portal.service.CategoryService;
import com.galgame.portal.vo.CategoryVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<CategoryVO> listCategories() {
        List<CategoryVO> categories = categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
                        .orderByAsc(Category::getId))
                .stream()
                .map(category -> new CategoryVO(String.valueOf(category.getId()), category.getName()))
                .toList();
        log.info("Category query completed: returned={}", categories.size());
        return categories;
    }
}
