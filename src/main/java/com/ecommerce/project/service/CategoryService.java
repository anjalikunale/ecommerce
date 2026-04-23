package com.ecommerce.project.service;

import java.util.List;

import com.ecommerce.project.dto.CategoryDTO;
import com.ecommerce.project.dto.CategoryResponse;
import com.ecommerce.project.model.Category;

public interface CategoryService {
	
	public CategoryResponse getCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);
	
	public CategoryDTO createCategory(CategoryDTO categoryDTO);

	public CategoryDTO deleteCategory(Long categoryID);

	public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryID);
	
}
