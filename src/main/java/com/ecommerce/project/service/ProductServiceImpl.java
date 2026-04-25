package com.ecommerce.project.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import javax.swing.SortOrder;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.dto.ProductResponse;
import com.ecommerce.project.exceptions.ResourceNotFoundException;
import com.ecommerce.project.model.Category;
import com.ecommerce.project.model.Product;
import com.ecommerce.project.repositories.CategoryRepository;
import com.ecommerce.project.repositories.ProductRepository;

@Service
public class ProductServiceImpl implements ProductService{
	
	@Autowired
	ProductRepository productRepository;
	
	@Autowired
	CategoryRepository categoryRepository;
	
	@Autowired
	ModelMapper modelMapper;
	
	@Autowired
	FileServiceImpl fileServiceImpl;
	
	@Value("${project.image}")
	private String path;

	@Override
	public ProductDTO addProduct(ProductDTO productDTO, Long categoryId) {
		Category category = categoryRepository.findById(categoryId)
				.orElseThrow(() -> new ResourceNotFoundException("Category", "categoryID", categoryId));
		Product product = modelMapper.map(productDTO, Product.class);
		product.setCategory(category);
		product.setSpecialPrice( product.getPrice() - (product.getDiscount()*0.01*product.getPrice()) );
		product.setImage("default.jpg");
		Product savedProduct = productRepository.save(product);
		
		return modelMapper.map(savedProduct, ProductDTO.class);
	}

	@Override
	public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sorOrder) {
		
		Sort sortByAndOrder = sorOrder.equalsIgnoreCase("asc")
				? Sort.by(sortBy).ascending()
						: Sort.by(sortBy).descending();
		
		Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
	
		Page<Product> productPage = productRepository.findAll(pageDetails);
		
		List<Product> products = productPage.getContent();
		
		List<ProductDTO> prudtsDTOs = products.stream()
				.map((product)-> modelMapper.map(product, ProductDTO.class))
				.toList();
		
		ProductResponse productResponse = new ProductResponse();
		productResponse.setContent(prudtsDTOs);
		productResponse.setPageNumber(productPage.getNumber());
		productResponse.setPageSize(productPage.getSize());
		productResponse.setTotalElements(productPage.getTotalElements());
		productResponse.setTotalPages(productPage.getTotalPages());
		productResponse.setLastPage(productPage.isLast());
		return productResponse;
	}
	
	
	
	@Override
	public ProductResponse getProductsByCategory(Long categoryID, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
		
		Category category = categoryRepository.findById(categoryID)
				.orElseThrow(()-> new ResourceNotFoundException("Category", "CategorID", categoryID));
		
		Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
				? Sort.by(sortBy).ascending()
						: Sort.by(sortBy).descending();
		
		Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
		
		Page<Product> pageProduct = productRepository.findByCategoryOrderByPriceAsc(category, pageDetails);
		
		List<Product> products = pageProduct.getContent();
		
		List<ProductDTO> productDTOs = products.stream()
				.map((product)->modelMapper.map(product, ProductDTO.class))
				.toList();
		
		ProductResponse productResponse = new ProductResponse();
		productResponse.setContent(productDTOs);
		productResponse.setPageNumber(pageProduct.getNumber());
		productResponse.setPageSize(pageProduct.getSize());
		productResponse.setTotalElements(pageProduct.getTotalElements());
		productResponse.setTotalPages(pageProduct.getTotalPages());
		productResponse.setLastPage(pageProduct.isLast());
		
		return productResponse;
	}

	
	
	@Override
	public ProductResponse getProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
		
		Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
				? Sort.by(sortBy).ascending()
						: Sort.by(sortBy).descending();
	
		Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
		
		Page<Product> pageProduct = productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%", pageDetails);
		
		List<Product> products = pageProduct.getContent();
		
		List<ProductDTO> productDTOs = products.stream()
				.map((product)-> modelMapper.map(product, ProductDTO.class))
				.toList();
		ProductResponse productResponse = new ProductResponse();
		
		productResponse.setContent(productDTOs);
		productResponse.setPageNumber(pageProduct.getNumber());
		productResponse.setPageSize(pageProduct.getSize());
		productResponse.setTotalElements(pageProduct.getTotalElements());
		productResponse.setTotalPages(pageProduct.getTotalPages());
		productResponse.setLastPage(pageProduct.isLast());
		
		return productResponse;
	}

	@Override
	public ProductDTO updateProduct(ProductDTO productDTO, Long productId) {
		Product existingProduct = productRepository.findById(productId)
				.orElseThrow(()-> new ResourceNotFoundException("Product", "productId", productId));
		
		Product product = modelMapper.map(productDTO, Product.class);
		
		existingProduct.setProductName(product.getProductName());
		existingProduct.setDescription(product.getDescription());
		existingProduct.setQuantity(product.getQuantity());
		existingProduct.setDiscount(product.getDiscount());
		existingProduct.setPrice(product.getPrice());
		existingProduct.setSpecialPrice(product.getPrice() - (product.getDiscount()*0.01*product.getPrice()));
		
		productRepository.save(existingProduct);
		
		return modelMapper.map(existingProduct, ProductDTO.class);
	}

	@Override
	public ProductDTO deleteProduct(Long productId) {
		Product product = productRepository.findById(productId)
				.orElseThrow(()->new ResourceNotFoundException("Product", "productId", productId));
		
		productRepository.delete(product);
		return modelMapper.map(product, ProductDTO.class);
	}

	@Override
	public ProductDTO updateProductImage(Long productId, MultipartFile file) throws IOException {
		Product existingProduct = productRepository.findById(productId)
				.orElseThrow(()-> new ResourceNotFoundException("Product", "productId", productId));
		
		existingProduct.setImage(fileServiceImpl.uploadProductImage(path, file));
		productRepository.save(existingProduct);
		
		return modelMapper.map(existingProduct, ProductDTO.class);
	}

}
