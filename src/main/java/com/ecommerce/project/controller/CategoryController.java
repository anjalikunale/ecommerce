package com.ecommerce.project.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.project.config.AppConstants;
import com.ecommerce.project.dto.CategoryDTO;
import com.ecommerce.project.dto.CategoryResponse;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.service.CategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class CategoryController {
	
	@Autowired
	private CategoryService categoryService;
	
	@GetMapping("/public/echo")
	public ResponseEntity<String> echoMessage(@RequestParam(name="message", defaultValue = "Hello World!") String message){
		return new ResponseEntity<>("Echoed message: "+message, HttpStatus.OK);
	}
	
	@GetMapping("/public/categories")
	public ResponseEntity<CategoryResponse> getCategories(
			@RequestParam(name="pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
			@RequestParam(name="pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
			@RequestParam(name="sortBy", defaultValue = AppConstants.SORT_CATEGORY_BY, required = false) String sortBy,
			@RequestParam(name="sortOrder", defaultValue = AppConstants.SORT_ORDER, required = false) String sortOrder){
		CategoryResponse categoryResponse = categoryService.getCategories(pageNumber, pageSize, sortBy, sortOrder);
		return new ResponseEntity<>(categoryResponse, HttpStatus.OK);
	}
	
	@PostMapping("/public/categories")
	public ResponseEntity<CategoryDTO> postCategories(@Valid @RequestBody CategoryDTO category) {
		CategoryDTO savedCategoryDTO = categoryService.createCategory(category);
		return new ResponseEntity<>(savedCategoryDTO, HttpStatus.CREATED);
	}
	
	@DeleteMapping("/admin/categories/{categoryID}")
	public ResponseEntity<CategoryDTO> deleteCategory(@PathVariable Long categoryID) {
			CategoryDTO deletedCategoryDTO = categoryService.deleteCategory(categoryID);
			return new ResponseEntity<>(deletedCategoryDTO, HttpStatus.OK);
	}
	
	@PutMapping("/public/categories/{categoryID}")
	public ResponseEntity<CategoryDTO> updateCategory(@Valid @RequestBody CategoryDTO categoryDTO, @PathVariable Long categoryID) {
			CategoryDTO savedCategoryDTO = categoryService.updateCategory(categoryDTO, categoryID);
			return new ResponseEntity<>(savedCategoryDTO, HttpStatus.OK);
	}
}
