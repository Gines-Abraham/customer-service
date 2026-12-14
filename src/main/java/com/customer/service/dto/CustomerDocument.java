package com.customer.service.dto;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("customers")
public record CustomerDocument(

        @Id
        String id,

        String documentNumber,

        String name,

        String email,

        String phone,

        String customerType,

        String profile

) {
}
