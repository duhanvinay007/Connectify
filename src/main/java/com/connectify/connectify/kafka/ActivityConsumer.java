package com.connectify.connectify.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ActivityConsumer {

    @KafkaListener(topics = "${app.kafka.activity-topic}")
    public void consume(ActivityEvent event) {
        log.info("Activity received: actor={}, type={}, target={}", event.actorId(), event.type(), event.targetId());
    }
}
