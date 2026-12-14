package com.customer.service.infraestructure.adapter.output;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class KafkaEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public Mono<Void> publish(
            String topic,
            String key,
            Object event) {

        return Mono.fromFuture(
                kafkaTemplate.send(topic, key, event)
        ).then();
    }

}
