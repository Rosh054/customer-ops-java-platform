package com.customerops.controller;

import com.customerops.dto.CustomerDtos.CustomerRequest;
import com.customerops.dto.CustomerDtos.CustomerResponse;
import com.customerops.service.CustomerService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping
    public List<CustomerResponse> list() {
        return customerService.list();
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) {
        return customerService.get(id);
    }

    @PostMapping
    public CustomerResponse create(@Valid @RequestBody CustomerRequest request, Authentication auth) {
        return customerService.create(request, auth.getName());
    }

    @PutMapping("/{id}")
    public CustomerResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequest request,
            Authentication auth
    ) {
        return customerService.update(id, request, auth.getName());
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id, Authentication auth) {
        customerService.delete(id, auth.getName());
    }
}
