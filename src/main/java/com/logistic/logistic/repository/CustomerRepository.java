package com.logistic.logistic.repository;

import com.logistic.logistic.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    // Helper to find existing customers by name so we don't create duplicates
    Customer findByName(String name);
}