package com.ecommerce.project.service;

import java.io.IOException;

import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.dto.ProductResponse;
import com.ecommerce.project.model.Product;

public interface ProductService {

	ProductDTO addProduct(ProductDTO productDTO, Long categoryId);

	ProductResponse getAllProducts();

	ProductResponse getProductsByCategory(Long categoryID);

	ProductResponse getProductByKeyword(String keyword);

	ProductDTO updateProduct(ProductDTO productDTO, Long productId);

	ProductDTO deleteProduct(Long productID);

	ProductDTO updateProductImage(Long productID, MultipartFile image) throws IOException;

}
