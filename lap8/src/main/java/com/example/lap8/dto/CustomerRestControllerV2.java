package com.example.lap8.dto;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.lap8.dto.CustomerResponseDTO;
import com.example.lap8.dto.CustomerResponseDTOV2;
import com.example.lap8.service.CustomerService;

@RestController
@RequestMapping("/api/v2/customers") // Path là /api/v2/...
@CrossOrigin(origins = "*")
public class CustomerRestControllerV2 {

    private final CustomerService customerService;

    @Autowired
    public CustomerRestControllerV2(CustomerService customerService) {
        this.customerService = customerService;
    }

    // GET ALL (V2 Response)
    @GetMapping
    public ResponseEntity<List<CustomerResponseDTOV2>> getAllCustomersV2() {
        List<CustomerResponseDTO> customers = customerService.getAllCustomers();
        
        // Convert V1 DTO -> V2 DTO
        List<CustomerResponseDTOV2> responseV2 = customers.stream()
                .map(CustomerResponseDTOV2::new)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(responseV2);
    }

    // GET BY ID (V2 Response)
    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTOV2> getCustomerByIdV2(@PathVariable Long id) {
        CustomerResponseDTO customer = customerService.getCustomerById(id);
        
        // Convert V1 DTO -> V2 DTO
        return ResponseEntity.ok(new CustomerResponseDTOV2(customer));
    }
    
    // Các method khác (POST, PUT...) bạn có thể implement tương tự nếu logic thay đổi
}