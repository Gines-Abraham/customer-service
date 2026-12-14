package com.customer.service.adapter.controller;

import com.customer.service.dto.CreateCustomerRequest;
import com.customer.service.dto.CustomerResponse;
import com.customer.service.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public Mono<ResponseEntity<CustomerResponse>> create(
            @Valid @RequestBody CreateCustomerRequest request) {

        return customerService.createCustomer(request)
                .map(CustomerResponse::from)
                .map(response ->
                        ResponseEntity.status(HttpStatus.CREATED)
                                .body(response)
                );
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<CustomerResponse>> findById(
            @PathVariable String id) {

        return customerService.findById(id)
                .map(CustomerResponse::from)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }
}
