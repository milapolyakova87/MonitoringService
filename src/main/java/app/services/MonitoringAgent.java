package app.services;

import app.model.ActionType;
import app.model.UserAction;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class MonitoringAgent {

    private static final Logger log = LoggerFactory.getLogger(MonitoringAgent.class);

    private final KafkaTemplate<String, UserAction> kafkaTemplate;

    @Value("${app.features.kafka-enabled:false}")
    private boolean kafkaEnabled;

    public void sendUserAction(UserAction action) {
        if (!kafkaEnabled) {
            log.debug("Отправка в Kafka отключена. Действие не будет отправлено: {}", action.getActionType());
            return;
        }

        ActionType actionType = action.getActionType();

        if (actionType == null) {
            log.warn("UserAction имеет null actionType");
            return;
        }

        try {
            String topic = actionType.getTopic();
            kafkaTemplate.send(topic, action);
            log.debug("Отправлено в Kafka: {} (тема: {})", actionType, topic);
        } catch (Exception e) {
            log.warn("Не удалось отправить сообщение в Kafka: {}", e.getMessage());
        }
    }
}