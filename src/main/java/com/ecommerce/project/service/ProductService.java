package com.ecommerce.project.service;

import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.dto.ProductResponse;
import com.ecommerce.project.model.Product;

public interface ProductService {

	ProductDTO addProduct(ProductDTO productDTO, Long categoryId);

	ProductResponse getAllProducts();

	ProductResponse getProductsByCategory(Long categoryID);

	ProductResponse getProductByKeyword(String keyword);

	ProductDTO updateProduct(Product product, Long productId);

	ProductDTO deleteProduct(Long productID);

}
