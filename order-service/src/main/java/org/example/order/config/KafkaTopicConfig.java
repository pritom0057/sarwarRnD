package org.example.order.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    public static final String ORDERS_TOPIC = "orders";
    public static final String ORDERS_DISPATCH_TOPIC = "orders.dispatch";
    public static final String ORDERS_MANUAL_TOPIC = "orders.manual";
    public static final String ORDERS_REPLAY_TOPIC = "orders.replay";
    public static final String ORDERS_PARTITIONED_TOPIC = "orders.partitioned";
    public static final String ORDERS_SCALING_TOPIC = "orders.scaling";

    @Bean
    public NewTopic ordersTopic() {
        return TopicBuilder.name(ORDERS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic ordersDispatchTopic() {
        return TopicBuilder.name(ORDERS_DISPATCH_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic ordersManualTopic() {
        return TopicBuilder.name(ORDERS_MANUAL_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic ordersReplayTopic() {
        return TopicBuilder.name(ORDERS_REPLAY_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic ordersPartitionedTopic() {
        return TopicBuilder.name(ORDERS_PARTITIONED_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic ordersScalingTopic() {
        return TopicBuilder.name(ORDERS_SCALING_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
