package com.example.lap8.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.lap8.dto.CustomerRequestDTO;
import com.example.lap8.dto.CustomerResponseDTO;
import com.example.lap8.dto.CustomerUpdateDTO;
import com.example.lap8.entity.Customer;
import com.example.lap8.entity.CustomerStatus;
import com.example.lap8.exception.DuplicateResourceException;
import com.example.lap8.exception.ResourceNotFoundException;
import com.example.lap8.repository.CustomerRepository;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {
    
    private final CustomerRepository customerRepository;
    
    public CustomerServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    
    @Override
    public List<CustomerResponseDTO> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Customer> pageResult = customerRepository.findAll(pageable);
        return pageResult.map(this::convertToDTO);
    }

    @Override
    public List<CustomerResponseDTO> getAllCustomers(Sort sort) {
        return customerRepository.findAll(sort)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<CustomerResponseDTO> getAllCustomers(int page, int size, Sort sort) {
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Customer> pageResult = customerRepository.findAll(pageable);
        return pageResult.map(this::convertToDTO);
    }
    
    @Override
    public CustomerResponseDTO getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        return convertToDTO(customer);
    }
    
    @Override
    public CustomerResponseDTO createCustomer(CustomerRequestDTO requestDTO) {
        // Check for duplicates
        if (customerRepository.existsByCustomerCode(requestDTO.getCustomerCode())) {
            throw new DuplicateResourceException("Customer code already exists: " + requestDTO.getCustomerCode());
        }
        
        if (customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + requestDTO.getEmail());
        }
        
        // Convert DTO to Entity
        Customer customer = new Customer(
            requestDTO.getCustomerCode(),
            requestDTO.getFullName(),
            requestDTO.getEmail(),
            requestDTO.getPhone(),
            requestDTO.getAddress()
        );
        
        // Save to database
        Customer savedCustomer = customerRepository.save(customer);
        
        // Convert Entity to Response DTO
        return convertToDTO(savedCustomer);
    }
    
    @Override
    public CustomerResponseDTO updateCustomer(Long id, CustomerRequestDTO requestDTO) {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
        
        // Check if email is being changed to an existing one
        if (!existingCustomer.getEmail().equals(requestDTO.getEmail()) 
            && customerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + requestDTO.getEmail());
        }
        
        // Update fields
        existingCustomer.setFullName(requestDTO.getFullName());
        existingCustomer.setEmail(requestDTO.getEmail());
        existingCustomer.setPhone(requestDTO.getPhone());
        existingCustomer.setAddress(requestDTO.getAddress());
        
        // Don't update customerCode (immutable)
        
        Customer updatedCustomer = customerRepository.save(existingCustomer);
        return convertToDTO(updatedCustomer);
    }
    
    @Override   
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with id: " + id);
        }
        customerRepository.deleteById(id);
    }
    
 // Task 5.1: Search Customers
    @Override
    public List<CustomerResponseDTO> searchCustomers(String keyword) {
        List<Customer> customers = customerRepository.searchCustomers(keyword);
        return customers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Task 5.2: Filter by Status
    @Override
    public List<CustomerResponseDTO> getCustomersByStatus(String statusStr) {
        try {
            // Chuyển String thành Enum (ACTIVE/INACTIVE)
            CustomerStatus status = CustomerStatus.valueOf(statusStr.toUpperCase());
            List<Customer> customers = customerRepository.findByStatus(status);
            return customers.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            // Nếu status không hợp lệ, trả về list rỗng hoặc ném lỗi tùy logic
            throw new ResourceNotFoundException("Invalid status: " + statusStr);
        }
    }

    // Task 5.3: Advanced Search
    @Override
    public List<CustomerResponseDTO> advancedSearch(String name, String email, String statusStr) {
        CustomerStatus status = null;
        if (statusStr != null && !statusStr.isEmpty()) {
            try {
                status = CustomerStatus.valueOf(statusStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                // Nếu status sai format trong advanced search, có thể coi như null (bỏ qua filter này)
                status = null; 
            }
        }

        List<Customer> customers = customerRepository.findByAdvancedSearch(name, email, status);
        return customers.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Helper: Convert Entity to DTO
    private CustomerResponseDTO convertToDTO(Customer customer) {
        return new CustomerResponseDTO(
            customer.getId(),
            customer.getCustomerCode(),
            customer.getFullName(),
            customer.getEmail(),
            customer.getPhone(),
            customer.getAddress(),
            customer.getStatus().name(),
            customer.getCreatedAt()
        );
    }

    // Task 7.2: Partial update (PATCH)
    @Override
    public CustomerResponseDTO partialUpdateCustomer(Long id, CustomerUpdateDTO updateDTO) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));

        // Only update non-null fields
        if (updateDTO.getFullName() != null) {
            customer.setFullName(updateDTO.getFullName());
        }
        if (updateDTO.getEmail() != null) {
            // check duplicate email
            if (!updateDTO.getEmail().equals(customer.getEmail()) && customerRepository.existsByEmail(updateDTO.getEmail())) {
                throw new DuplicateResourceException("Email already exists: " + updateDTO.getEmail());
            }
            customer.setEmail(updateDTO.getEmail());
        }
        if (updateDTO.getPhone() != null) {
            customer.setPhone(updateDTO.getPhone());
        }
        if (updateDTO.getAddress() != null) {
            customer.setAddress(updateDTO.getAddress());
        }

        Customer saved = customerRepository.save(customer);
        return convertToDTO(saved);
    }
}