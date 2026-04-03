package org.example.orderservicelogistics.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {
    @Bean
    public NewTopic newTopic(){
        return TopicBuilder.name("order").build();
    }

    @Bean
    public NewTopic cancelOrderTopic(){
        return TopicBuilder.name("cancel-order").build();
    }
}
