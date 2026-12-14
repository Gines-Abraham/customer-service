package com.customer.service.infraestructure.adapter.output;

import com.customer.service.dto.Customer;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Repository
public class CustomerCacheRepository {

    private final ReactiveRedisTemplate<String, Customer> redisTemplate;

    private static final Duration TTL =
            Duration.ofMinutes(10);

    public CustomerCacheRepository(
            ReactiveRedisTemplate<String, Customer> redisTemplate) {

        this.redisTemplate = redisTemplate;
    }

    public Mono<Customer> findById(String id) {

        return redisTemplate.opsForValue()
                .get("CUSTOMER:" + id);
    }

    public Mono<Boolean> save(Customer customer) {

        return redisTemplate.opsForValue()
                .set(
                        "CUSTOMER:" + customer.id(),
                        customer,
                        TTL
                );
    }

    public Mono<Boolean> delete(String id) {

        return redisTemplate.delete(
                "CUSTOMER:" + id
        ).map(deleted -> deleted > 0);
    }

}
