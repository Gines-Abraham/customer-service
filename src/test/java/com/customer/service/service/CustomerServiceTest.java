package com.customer.service.service;

import com.customer.service.domain.CustomerProfile;
import com.customer.service.domain.CustomerType;
import com.customer.service.dto.CreateCustomerRequest;
import com.customer.service.dto.Customer;
import com.customer.service.dto.CustomerDocument;
import com.customer.service.infraestructure.adapter.output.CustomerCacheRepository;
import com.customer.service.infraestructure.adapter.output.KafkaEventPublisher;
import com.customer.service.infraestructure.repository.CustomerRepository;
import com.customer.service.util.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomerServiceTest {

    private CustomerRepository repository;
    private CustomerCacheRepository cacheRepository;
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        repository = mock(CustomerRepository.class);
        cacheRepository = mock(CustomerCacheRepository.class);
        customerService = new CustomerService(
                repository,
                cacheRepository,
                mock(KafkaEventPublisher.class)
        );
    }

    @Test
    void createCustomerSavesAndReturnsCustomer() {
        CreateCustomerRequest request = request(
                CustomerType.PERSONAL,
                CustomerProfile.NORMAL
        );
        CustomerDocument savedDocument = new CustomerDocument(
                "customer-1",
                request.documentNumber(),
                request.name(),
                request.email(),
                request.phone(),
                request.customerType().name(),
                request.profile().name()
        );
        when(repository.findByDocumentNumber(request.documentNumber()))
                .thenReturn(Mono.empty());
        when(repository.save(new CustomerDocument(
                null,
                request.documentNumber(),
                request.name(),
                request.email(),
                request.phone(),
                request.customerType().name(),
                request.profile().name()
        ))).thenReturn(Mono.just(savedDocument));

        Customer result = customerService.createCustomer(request).block();

        assertEquals(new Customer(
                "customer-1",
                request.documentNumber(),
                request.name(),
                request.email(),
                request.phone(),
                CustomerType.PERSONAL,
                CustomerProfile.NORMAL
        ), result);
    }

    @Test
    void createCustomerRejectsDuplicateDocumentNumber() {
        CreateCustomerRequest request = request(
                CustomerType.PERSONAL,
                CustomerProfile.NORMAL
        );
        when(repository.findByDocumentNumber(request.documentNumber()))
                .thenReturn(Mono.just(new CustomerDocument(
                        "existing",
                        request.documentNumber(),
                        "Existing customer",
                        request.email(),
                        request.phone(),
                        CustomerType.PERSONAL.name(),
                        CustomerProfile.NORMAL.name()
                )));

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.createCustomer(request).block()
        );

        assertEquals("El cliente ya existe", exception.getMessage());
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void createCustomerRejectsPersonalCustomerWithPymeProfile() {
        assertInvalidCustomer(
                request(CustomerType.PERSONAL, CustomerProfile.PYME),
                "Un cliente personal no puede ser PYME"
        );
    }

    @Test
    void createCustomerRejectsBusinessCustomerWithVipProfile() {
        assertInvalidCustomer(
                request(CustomerType.BUSINESS, CustomerProfile.VIP),
                "Un cliente empresarial no puede ser VIP"
        );
    }

    @Test
    void findByIdLoadsFromRepositoryAndCachesCustomer() {
        CustomerDocument document = document("customer-1");
        Customer expected = customer("customer-1");
        when(cacheRepository.findById(document.id())).thenReturn(Mono.empty());
        when(repository.findById(document.id())).thenReturn(Mono.just(document));
        when(cacheRepository.save(expected)).thenReturn(Mono.just(true));

        Customer result = customerService.findById(document.id()).block();

        assertEquals(expected, result);
        verify(cacheRepository).save(expected);
    }

    @Test
    void findByIdReturnsCustomerWhenCachingFails() {
        CustomerDocument document = document("customer-1");
        Customer expected = customer("customer-1");
        when(cacheRepository.findById(document.id())).thenReturn(Mono.empty());
        when(repository.findById(document.id())).thenReturn(Mono.just(document));
        when(cacheRepository.save(expected))
                .thenReturn(Mono.error(new IllegalStateException("Cache unavailable")));

        Customer result = customerService.findById(document.id()).block();

        assertEquals(expected, result);
    }

    @Test
    void findByIdReturnsEmptyWhenCustomerDoesNotExist() {
        when(cacheRepository.findById("missing")).thenReturn(Mono.empty());
        when(repository.findById("missing")).thenReturn(Mono.empty());

        Customer result = customerService.findById("missing").block();

        assertNull(result);
        verify(cacheRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private void assertInvalidCustomer(
            CreateCustomerRequest request,
            String expectedMessage
    ) {
        when(repository.findByDocumentNumber(request.documentNumber()))
                .thenReturn(Mono.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> customerService.createCustomer(request).block()
        );

        assertEquals(expectedMessage, exception.getMessage());
        verify(repository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private CreateCustomerRequest request(
            CustomerType customerType,
            CustomerProfile profile
    ) {
        return new CreateCustomerRequest(
                "12345678A",
                "Ada Lovelace",
                "ada@example.com",
                "600123456",
                customerType,
                profile
        );
    }

    private CustomerDocument document(String id) {
        return new CustomerDocument(
                id,
                "12345678A",
                "Ada Lovelace",
                "ada@example.com",
                "600123456",
                CustomerType.PERSONAL.name(),
                CustomerProfile.NORMAL.name()
        );
    }

    private Customer customer(String id) {
        return new Customer(
                id,
                "12345678A",
                "Ada Lovelace",
                "ada@example.com",
                "600123456",
                CustomerType.PERSONAL,
                CustomerProfile.NORMAL
        );
    }
}
