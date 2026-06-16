package com.connectify.connectify.kafka;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ActivityPublisher {

    private final KafkaTemplate<String, ActivityEvent> kafkaTemplate;

    @Value("${app.kafka.activity-topic}")
    private String topicName;

    public void publish(ActivityEvent event) {
        kafkaTemplate.send(topicName, event.actorId().toString(), event);
    }
}
