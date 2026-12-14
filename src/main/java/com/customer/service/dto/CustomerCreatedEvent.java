package com.customer.service.dto;

import com.customer.service.domain.CustomerProfile;
import com.customer.service.domain.CustomerType;

public record CustomerCreatedEvent(

        String customerId,
        String documentNumber,
        CustomerType customerType,
        CustomerProfile profile

) {
}
