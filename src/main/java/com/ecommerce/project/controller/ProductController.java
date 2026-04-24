package com.ecommerce.project.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
import org.springframework.web.multipart.MultipartFile;

import com.ecommerce.project.dto.ProductDTO;
import com.ecommerce.project.dto.ProductResponse;
import com.ecommerce.project.service.ProductService;

@RestController
@RequestMapping("/api")
public class ProductController {
	
	@Autowired
	ProductService productService;
	
	@PostMapping("/admin/categories/{categoryID}/product")
	public ResponseEntity<ProductDTO> addProduct(@RequestBody ProductDTO productDTO, @PathVariable Long categoryID){
		
		ProductDTO savedProductDTO =productService.addProduct(productDTO, categoryID);
		
		return new ResponseEntity<>(savedProductDTO, HttpStatus.CREATED);
	}
	
	@GetMapping("/public/products")
	public ResponseEntity<ProductResponse> getAllProducts(){
		ProductResponse productResponse = productService.getAllProducts();
		return new ResponseEntity<>(productResponse, HttpStatus.OK);
	}
	
	@GetMapping("/public/categories/{categoryID}/products")
	public ResponseEntity<ProductResponse> getProductsByCategory(@PathVariable Long categoryID){
		ProductResponse productResponse = productService.getProductsByCategory(categoryID);
		return new ResponseEntity<>(productResponse, HttpStatus.FOUND);
	}
	
	@GetMapping("/public/products/{keyword}")
	public ResponseEntity<ProductResponse> getProductsByKeyword(@PathVariable String keyword){
		ProductResponse productResponse = productService.getProductByKeyword(keyword);
		return new ResponseEntity<>(productResponse, HttpStatus.FOUND);
	}
	
	@PutMapping("/admin/products/{productID}")
	public ResponseEntity<ProductDTO> updateProduct(@RequestBody ProductDTO productDTO, @PathVariable Long productID){
		ProductDTO savedProductDTO = productService.updateProduct(productDTO, productID);
		return new ResponseEntity<>(savedProductDTO, HttpStatus.OK);
	}
	
	@DeleteMapping("/admin/products/{productID}")
	public ResponseEntity<ProductDTO> deleteProduct(@PathVariable Long productID){
		ProductDTO productDTO=productService.deleteProduct(productID);
		return new ResponseEntity<>(productDTO, HttpStatus.OK);
	}
	
	@PutMapping("/admin/products/{productID}/image")
	public ResponseEntity<ProductDTO> updateProductImage(@PathVariable Long productID, @RequestParam ("image") MultipartFile image) throws IOException{
		ProductDTO updatedProductDTO = productService.updateProductImage(productID, image);
		return new ResponseEntity<>(updatedProductDTO, HttpStatus.OK);
	}
}





















