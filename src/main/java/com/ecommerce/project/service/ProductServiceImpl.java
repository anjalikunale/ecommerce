package com.ecommerce.project.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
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
	public ProductResponse getAllProducts() {
		List<Product> products = productRepository.findAll();
		List<ProductDTO> prudtsDTOs = products.stream()
				.map((product)-> modelMapper.map(product, ProductDTO.class))
				.toList();
		ProductResponse productResponse = new ProductResponse();
		productResponse.setContent(prudtsDTOs);
		return productResponse;
	}
	
	@Override
	public ProductResponse getProductsByCategory(Long categoryID) {
		Category category = categoryRepository.findById(categoryID)
				.orElseThrow(()-> new ResourceNotFoundException("Category", "CategorID", categoryID));
		
		List<Product> products = productRepository.findByCategoryOrderByPriceAsc(category);
		
		List<ProductDTO> productDTOs = products.stream()
				.map((product)->modelMapper.map(product, ProductDTO.class))
				.toList();
		
		ProductResponse productResponse = new ProductResponse();
		productResponse.setContent(productDTOs);
		
		return productResponse;
	}

	@Override
	public ProductResponse getProductByKeyword(String keyword) {
		List<Product> products = productRepository.findByProductNameLikeIgnoreCase("%"+keyword+"%");
		List<ProductDTO> productDTOs = products.stream()
				.map((product)-> modelMapper.map(product, ProductDTO.class))
				.toList();
		ProductResponse productResponse = new ProductResponse();
		productResponse.setContent(productDTOs);
		return productResponse;
	}

	@Override
	public ProductDTO updateProduct(ProductDTO productDTO, Long productId) {
		Product existingProduct = productRepository.findById(productId)
				.orElseThrow(()-> new ResourceNotFoundException("Product", "ProductId", productId));
		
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
	public ProductDTO deleteProduct(Long productID) {
		Product product = productRepository.findById(productID)
				.orElseThrow(()->new ResourceNotFoundException("Product", "ProductID", productID));
		
		productRepository.delete(product);
		return modelMapper.map(product, ProductDTO.class);
	}

	@Override
	public ProductDTO updateProductImage(Long productID, MultipartFile file) throws IOException {
		Product existingProduct = productRepository.findById(productID)
				.orElseThrow(()-> new ResourceNotFoundException("Product", "ProductID", productID));
		
		String path = "./images";
		existingProduct.setImage(uploadProductImage(path, file));
		productRepository.save(existingProduct);
		
		return modelMapper.map(existingProduct, ProductDTO.class);
	}

	private String uploadProductImage(String path, MultipartFile file) throws IOException {
		String originalFileName = file.getOriginalFilename();
		
		String randomID = UUID.randomUUID().toString();
		
		String fileName = randomID.concat(originalFileName.substring(originalFileName.lastIndexOf('.')));
		
		String filePath = path + File.separator + fileName;
		
		File folder = new File(path);
		
		if(!folder.exists()) {
			folder.mkdir();
		}
		
		Files.copy(file.getInputStream(), Paths.get(filePath));
		
		return fileName;
	}

}

















