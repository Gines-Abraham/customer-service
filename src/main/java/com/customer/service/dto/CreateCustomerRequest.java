package com.customer.service.dto;

import com.customer.service.domain.CustomerProfile;
import com.customer.service.domain.CustomerType;

public record CreateCustomerRequest(

        String documentNumber,
        String name,
        String email,
        String phone,
        CustomerType customerType,
        CustomerProfile profile

) {
}
