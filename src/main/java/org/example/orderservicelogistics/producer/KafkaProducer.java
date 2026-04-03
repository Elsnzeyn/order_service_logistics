package org.example.orderservicelogistics.producer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.orderservicelogistics.event.OrderCancelledEvent;
import org.example.orderservicelogistics.event.OrderConfirmedEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class KafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendOrderConfirmedEvent(OrderConfirmedEvent orderConfirmedEvent){
    Message<OrderConfirmedEvent> message = MessageBuilder.withPayload(orderConfirmedEvent)
            .setHeader(KafkaHeaders.TOPIC, "order")
            .build();
    kafkaTemplate.send(message);

    log.info("{} order confirmed event is published.", orderConfirmedEvent.getOrderId());}

    public void sendCancelOrderEvent(OrderCancelledEvent orderCancelledEvent){
        Message<OrderCancelledEvent> message = MessageBuilder
                .withPayload(orderCancelledEvent)
                .setHeader(KafkaHeaders.TOPIC, "cancel-order")
                .build();
        log.info("{} cancelled event is published.", orderCancelledEvent.getOrderId());
    kafkaTemplate.send(message);
    }
}
