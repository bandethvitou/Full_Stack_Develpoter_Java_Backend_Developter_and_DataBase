package com.example.ICT_final_assingments.controller;

import com.example.ICT_final_assingments.model.Product;
import com.example.ICT_final_assingments.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/books")
public class ProductController {

    @Autowired
    private ProductRepository productRepository;

    @GetMapping("/all")
    public String getAllProducts(Model model) {
        List<Product> products = productRepository.findAll();
        model.addAttribute("books", products);
        model.addAttribute("totalBooks", products.size());
        System.out.println("Books found: " + products.size());
        return "display";
    }

    @GetMapping("/add")
    public String showAddform(Model model) {
        // For add mode, pass a new Product
        Product product = new Product();
        model.addAttribute("book", product);
        return "book-form";
    }

    @PostMapping("/save")
    public String saveProduct(@ModelAttribute("book") Product product) {
        productRepository.save(product);
        return "redirect:/books/all";
    }

    @GetMapping("/edit/{id}")
    public String showEditform(@PathVariable Long id, Model model) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        model.addAttribute("book", product);
        return "book-form";
    }

    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable Long id, @ModelAttribute("book") Product product) {
        // Get existing product
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Update all fields
        existingProduct.setTitle(product.getTitle());
        existingProduct.setAuthor(product.getAuthor());
        existingProduct.setDescription(product.getDescription());
        existingProduct.setLanguage(product.getLanguage());
        existingProduct.setPrice(product.getPrice());
        existingProduct.setIsbn(product.getIsbn());
        existingProduct.setPublicationYear(product.getPublicationYear());
        existingProduct.setPages(product.getPages());
        existingProduct.setPublisher(product.getPublisher());
        existingProduct.setStockQuantity(product.getStockQuantity());

        productRepository.save(existingProduct);
        return "redirect:/books/all";
    }

    @PostMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        productRepository.deleteById(id);
        return "redirect:/books/all";
    }
}