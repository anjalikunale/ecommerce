package com.ecommerce.project.dto;

public class CategoryDTO {
	private Long categoryID;
	private String CategoryName;
	
	public CategoryDTO() {
		super();
	}

	public CategoryDTO(Long categoryID, String categoryName) {
		super();
		this.categoryID = categoryID;
		CategoryName = categoryName;
	}

	public Long getCategoryID() {
		return categoryID;
	}

	public void setCategoryID(Long categoryID) {
		this.categoryID = categoryID;
	}

	public String getCategoryName() {
		return CategoryName;
	}

	public void setCategoryName(String categoryName) {
		CategoryName = categoryName;
	}
	
	
}
