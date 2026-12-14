package com.customer.service.config;

import com.customer.service.dto.Customer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.*;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class RedisConfig {

    @Bean
    public ReactiveRedisTemplate<String, Customer>
    customerRedisTemplate(
            ReactiveRedisConnectionFactory factory,
            ObjectMapper objectMapper) {

        RedisSerializer<String> keySerializer =
                new StringRedisSerializer();

        JacksonJsonRedisSerializer<Customer> valueSerializer =
                new JacksonJsonRedisSerializer<>(
                        objectMapper,
                        Customer.class
                );

        RedisSerializationContext<String, Customer> context =
                RedisSerializationContext
                        .<String, Customer>newSerializationContext(
                                keySerializer
                        )
                        .value(valueSerializer)
                        .hashKey(keySerializer)
                        .hashValue(valueSerializer)
                        .build();

        return new ReactiveRedisTemplate<>(
                factory,
                context
        );
    }

}
