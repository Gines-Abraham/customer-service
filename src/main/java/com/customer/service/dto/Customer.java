package com.customer.service.dto;

import com.customer.service.domain.CustomerProfile;
import com.customer.service.domain.CustomerType;

public record Customer(

        String id,
        String documentNumber,
        String name,
        String email,
        String phone,
        CustomerType customerType,
        CustomerProfile profile

) {
}
