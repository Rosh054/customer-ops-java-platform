package com.customerops.service;

import com.customerops.dto.CustomerDtos.CustomerRequest;
import com.customerops.dto.CustomerDtos.CustomerResponse;
import com.customerops.exception.ApiException;
import com.customerops.model.Customer;
import com.customerops.repository.CustomerRepository;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final AuditService auditService;

    public CustomerService(CustomerRepository customers, AuditService auditService) {
        this.customers = customers;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    @Cacheable(cacheNames = "customers")
    public List<CustomerResponse> list() {
        return customers.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return toResponse(require(id));
    }

    @Transactional
    @CacheEvict(cacheNames = "customers", allEntries = true)
    public CustomerResponse create(CustomerRequest request, String actor) {
        if (customers.existsByEmail(request.email())) {
            throw new ApiException(HttpStatus.CONFLICT, "Customer email already exists");
        }
        Customer c = new Customer();
        apply(c, request);
        customers.save(c);
        auditService.record(actor, "CREATE", "Customer", c.getId(), c.getEmail());
        return toResponse(c);
    }

    @Transactional
    @CacheEvict(cacheNames = "customers", allEntries = true)
    public CustomerResponse update(Long id, CustomerRequest request, String actor) {
        Customer c = require(id);
        customers.findByEmail(request.email()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new ApiException(HttpStatus.CONFLICT, "Customer email already exists");
            }
        });
        apply(c, request);
        auditService.record(actor, "UPDATE", "Customer", c.getId(), c.getEmail());
        return toResponse(c);
    }

    @Transactional
    @CacheEvict(cacheNames = "customers", allEntries = true)
    public void delete(Long id, String actor) {
        Customer c = require(id);
        customers.delete(c);
        auditService.record(actor, "DELETE", "Customer", id, c.getEmail());
    }

    private Customer require(Long id) {
        return customers.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    private void apply(Customer c, CustomerRequest request) {
        c.setName(request.name());
        c.setEmail(request.email());
        c.setPhone(request.phone());
        c.setStatus(request.status() == null || request.status().isBlank() ? "ACTIVE" : request.status());
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getName(), c.getEmail(), c.getPhone(), c.getStatus(),
                c.getCreatedAt(), c.getUpdatedAt()
        );
    }
}
