package com.customer.service.dto;

import com.customer.service.domain.CustomerProfile;
import com.customer.service.domain.CustomerType;

public record CustomerResponse(
        String id,
        String documentNumber,
        String name,
        String email,
        String phone,
        CustomerType customerType,
        CustomerProfile profile
) {
    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(
                customer.id(),
                customer.documentNumber(),
                customer.name(),
                customer.email(),
                customer.phone(),
                customer.customerType(),
                customer.profile()
        );
    }
}