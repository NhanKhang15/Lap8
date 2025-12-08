package com.example.lap8.controller;

// Import static cho HATEOAS
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.lap8.dto.CustomerRequestDTO;
import com.example.lap8.dto.CustomerResponseDTO;
import com.example.lap8.dto.CustomerUpdateDTO;
import com.example.lap8.service.CustomerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerRestController {

    private final CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // GET all customers (supports pagination and sorting)
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllCustomers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        Map<String, Object> response = new HashMap<>();

        if (sortBy != null && !sortBy.isEmpty()) {
            Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
            Page<CustomerResponseDTO> customerPage = customerService.getAllCustomers(page, size, sort);
            response.put("customers", customerPage.getContent());
            response.put("currentPage", customerPage.getNumber());
            response.put("totalItems", customerPage.getTotalElements());
            response.put("totalPages", customerPage.getTotalPages());
            return ResponseEntity.ok(response);
        } else {
            Page<CustomerResponseDTO> customerPage = customerService.getAllCustomers(page, size);
            response.put("customers", customerPage.getContent());
            response.put("currentPage", customerPage.getNumber());
            response.put("totalItems", customerPage.getTotalElements());
            response.put("totalPages", customerPage.getTotalPages());
            return ResponseEntity.ok(response);
        }
    }

    // GET customer by ID
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {
        CustomerResponseDTO customer = customerService.getCustomerById(id);

        // 1. Link đến chính nó (Self Rel)
        // Kết quả: "href": "http://localhost:8080/api/customers/1"
        customer.add(linkTo(methodOn(CustomerRestController.class).getCustomerById(id)).withSelfRel());

        // 2. Link đến danh sách tất cả (All Customers)
        // Vì Exercise 6 hàm getAllCustomers có tham số, ta cần truyền tham số mặc định
        // vào đây để Spring tạo đúng URL
        // Kết quả: "href":
        // "http://localhost:8080/api/customers?page=0&size=10&sortBy=id&sortDir=asc"
        customer.add(linkTo(methodOn(CustomerRestController.class)
                .getAllCustomers(0, 10, "id", "asc")).withRel("all-customers"));

        return ResponseEntity.ok(customer);
    }

    // POST create new customer
    @PostMapping
    public ResponseEntity<CustomerResponseDTO> createCustomer(@Valid @RequestBody CustomerRequestDTO requestDTO) {
        CustomerResponseDTO createdCustomer = customerService.createCustomer(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
    }

    // PUT update customer
    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO requestDTO) {
        CustomerResponseDTO updatedCustomer = customerService.updateCustomer(id, requestDTO);
        return ResponseEntity.ok(updatedCustomer);
    }

    // DELETE customer
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Customer deleted successfully");
        return ResponseEntity.ok(response);
    }

    // // GET search customers
    // @GetMapping("/search")
    // public ResponseEntity<List<CustomerResponseDTO>>
    // searchCustomers(@RequestParam String keyword) {
    // List<CustomerResponseDTO> customers =
    // customerService.searchCustomers(keyword);
    // return ResponseEntity.ok(customers);
    // }

    // // GET customers by status
    // @GetMapping("/status/{status}")
    // public ResponseEntity<List<CustomerResponseDTO>>
    // getCustomersByStatus(@PathVariable String status) {
    // List<CustomerResponseDTO> customers =
    // customerService.getCustomersByStatus(status);
    // return ResponseEntity.ok(customers);
    // }

    @GetMapping("/search")
    public ResponseEntity<List<CustomerResponseDTO>> searchCustomers(@RequestParam String keyword) {
        List<CustomerResponseDTO> customers = customerService.searchCustomers(keyword);
        return ResponseEntity.ok(customers);
    }

    // Task 5.2: Customers by status (Đã có trong file của bạn)
    @GetMapping("/status/{status}")
    public ResponseEntity<List<CustomerResponseDTO>> getCustomersByStatus(@PathVariable String status) {
        List<CustomerResponseDTO> customers = customerService.getCustomersByStatus(status);
        return ResponseEntity.ok(customers);
    }

    // Task 5.3: Advanced Search (THÊM MỚI ĐOẠN NÀY)
    @GetMapping("/advanced-search")
    public ResponseEntity<List<CustomerResponseDTO>> advancedSearch(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String status) {

        List<CustomerResponseDTO> customers = customerService.advancedSearch(name, email, status);
        return ResponseEntity.ok(customers);
    }

    // PATCH partial update
    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> partialUpdateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerUpdateDTO updateDTO) {

        CustomerResponseDTO updated = customerService.partialUpdateCustomer(id, updateDTO);
        return ResponseEntity.ok(updated);
    }
}
