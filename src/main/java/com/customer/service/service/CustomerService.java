package com.customer.service.service;

import com.customer.service.domain.*;
import com.customer.service.dto.CreateCustomerRequest;
import com.customer.service.dto.Customer;
import com.customer.service.dto.CustomerDocument;
import com.customer.service.infraestructure.adapter.output.CustomerCacheRepository;
import com.customer.service.infraestructure.adapter.output.KafkaEventPublisher;
import com.customer.service.infraestructure.repository.CustomerRepository;
import com.customer.service.util.BusinessException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerCacheRepository cacheRepository;
    private final KafkaEventPublisher eventPublisher;

    public CustomerService(
            CustomerRepository repository,
            CustomerCacheRepository cacheRepository,
            KafkaEventPublisher eventPublisher) {

        this.repository = repository;
        this.cacheRepository = cacheRepository;
        this.eventPublisher = eventPublisher;
    }

    public Mono<Customer> createCustomer(
            CreateCustomerRequest request) {

        return repository
                .findByDocumentNumber(request.documentNumber())
                .flatMap(existing ->
                        Mono.<Customer>error(
                                new BusinessException(
                                        "El cliente ya existe"
                                )
                        )
                )
                .switchIfEmpty(
                        Mono.defer(() -> {

                            validateCustomer(request);

                            CustomerDocument document =
                                    new CustomerDocument(
                                            null,
                                            request.documentNumber(),
                                            request.name(),
                                            request.email(),
                                            request.phone(),
                                            request.customerType().name(),
                                            request.profile().name()
                                    );

                            return repository.save(document)
                                    .map(this::toDomain);
                        })
                );
    }

    public Mono<Customer> findById(String id) {

        return cacheRepository.findById(id)
                .switchIfEmpty(
                        repository.findById(id)
                                .map(this::toDomain)
                                .flatMap(customer ->
                                        cacheRepository.save(customer)
                                                .onErrorReturn(false)
                                                .thenReturn(customer)
                                )
                );
    }

    private void validateCustomer(
            CreateCustomerRequest request) {

        if (request.customerType() == CustomerType.PERSONAL
                && request.profile() == CustomerProfile.PYME) {

            throw new BusinessException(
                    "Un cliente personal no puede ser PYME"
            );
        }

        if (request.customerType() == CustomerType.BUSINESS
                && request.profile() == CustomerProfile.VIP) {

            throw new BusinessException(
                    "Un cliente empresarial no puede ser VIP"
            );
        }
    }

    private Customer toDomain(CustomerDocument document) {

        return new Customer(
                document.id(),
                document.documentNumber(),
                document.name(),
                document.email(),
                document.phone(),
                CustomerType.valueOf(document.customerType()),
                CustomerProfile.valueOf(document.profile())
        );
    }

}
