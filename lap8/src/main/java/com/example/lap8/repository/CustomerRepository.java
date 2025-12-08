package com.example.lap8.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.lap8.entity.Customer;
import com.example.lap8.entity.CustomerStatus;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    Optional<Customer> findByCustomerCode(String customerCode);
    
    Optional<Customer> findByEmail(String email);
    
    boolean existsByCustomerCode(String customerCode);
    
    boolean existsByEmail(String email);
    
    // Task 5.2: Filter by Status (Sửa String -> CustomerStatus để khớp với Entity)
    List<Customer> findByStatus(CustomerStatus status);
    
    // Task 5.1: Search Customers (Đã có sẵn trong file của bạn)
    @Query("SELECT c FROM Customer c WHERE " +
           "LOWER(c.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.email) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.customerCode) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Customer> searchCustomers(@Param("keyword") String keyword);

    // Task 5.3: Advanced Search (Thêm mới)
    @Query("SELECT c FROM Customer c WHERE " +
           "(:name IS NULL OR LOWER(c.fullName) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:email IS NULL OR LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:status IS NULL OR c.status = :status)")
    List<Customer> findByAdvancedSearch(@Param("name") String name, 
                                        @Param("email") String email, 
                                        @Param("status") CustomerStatus status);
}
