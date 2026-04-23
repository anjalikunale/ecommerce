package com.ecommerce.project.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.project.dto.CategoryDTO;
import com.ecommerce.project.dto.CategoryResponse;
import com.ecommerce.project.exceptions.APIException;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.repositories.CategoryRepository;

@Service
public class CategoryServiceImpl implements CategoryService{
	
	@Autowired
	CategoryRepository categoryRepository;
	
	@Autowired
	ModelMapper modelMapper;

	@Override
	public CategoryResponse getCategories(Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
		Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc") 
				? Sort.by(sortBy).ascending()
				: Sort.by(sortBy).descending();
		
		Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
		Page<Category> categoryPage = categoryRepository.findAll(pageDetails);
		
		List<Category> categories = categoryPage.getContent();
		
		if(categories.size()==0) {
			throw new APIException("Resources Not Found");
		}
		
		List<CategoryDTO> categoryDTOs = categories.stream()
				.map((category)-> modelMapper.map(category, CategoryDTO.class))
				.toList();
		
		CategoryResponse categoryResponse = new CategoryResponse();
		categoryResponse.setContent(categoryDTOs);
		categoryResponse.setPageNumber(categoryPage.getNumber());
		categoryResponse.setPageSize(categoryPage.getSize());
		categoryResponse.setTotalElements(categoryPage.getTotalElements());
		categoryResponse.setTotalPages(categoryPage.getTotalPages());
		categoryResponse.setLastPage(categoryPage.isLast());
		
		return categoryResponse;
	}

	@Override
	public CategoryDTO createCategory(CategoryDTO categoryDTO) {
		Category existingCategory = categoryRepository.findByCategoryName(categoryDTO.getCategoryName());
		if(existingCategory!=null) {
			throw new APIException("Category with category Name "+categoryDTO.getCategoryName()+" already exists");
		}
		Category category = modelMapper.map(categoryDTO, Category.class);
		Category savedCategory = categoryRepository.save(category);
		CategoryDTO savedCategoryDTO = modelMapper.map(savedCategory, CategoryDTO.class);
		return savedCategoryDTO;
	}

	@Override
	public CategoryDTO deleteCategory(Long categoryID) {
		
		Category category = categoryRepository.findById(categoryID)
				.orElseThrow(()-> new ResourceNotFoundException("Category", "CategoryID", categoryID));
		
		categoryRepository.delete(category);
		return modelMapper.map(category, CategoryDTO.class);
	}

	@Override
	public CategoryDTO updateCategory(CategoryDTO categoryDTO, Long categoryID) {
		Category existingCategory = categoryRepository.findById(categoryID)
				.orElseThrow(()-> new ResourceNotFoundException("Category", "CategoryID", categoryID));
		
		Category doesPreExist = categoryRepository.findByCategoryName(categoryDTO.getCategoryName());
		if(doesPreExist!=null) {
			throw new APIException("Category with category Name "+categoryDTO.getCategoryName()+" already exists");
		}
		
		existingCategory.setCategoryName(categoryDTO.getCategoryName());
		
		Category savedCategory = categoryRepository.save(existingCategory);
		CategoryDTO savedCategoryDTO = modelMapper.map(savedCategory, CategoryDTO.class);
		
		return savedCategoryDTO;
		
	}
	
}
