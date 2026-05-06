package com.manus.bank.infrastructure.event;

import com.manus.bank.domain.entity.Transaction;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/**
 * Publisher de eventos de transação para o Kafka.
 * 
 * Responsável por serializar a transação e publicar no tópico 'bank-transactions'
 * para que o TransactionEventConsumer processe de forma assíncrona.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventPublisher {
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    /**
     * Publica um evento de transação no Kafka.
     * 
     * @param transaction A transação a ser publicada
     * @throws RuntimeException Se falhar ao serializar ou publicar
     */
    public void publishTransactionEvent(Transaction transaction) {
        try {
            String message = objectMapper.writeValueAsString(transaction);
            
            // Envia a mensagem de forma assíncrona com callback
            kafkaTemplate.send("bank-transactions", transaction.getId(), message)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            log.error("Erro ao publicar evento de transação no Kafka: {}", transaction.getId(), ex);
                            throw new RuntimeException("Falha ao publicar transação no Kafka: " + ex.getMessage(), ex);
                        } else {
                            log.info("Evento de transação publicado com sucesso no Kafka. " +
                                    "TransactionId: {}, Partition: {}, Offset: {}", 
                                    transaction.getId(),
                                    result.getRecordMetadata().partition(),
                                    result.getRecordMetadata().offset());
                        }
                    });
            
        } catch (Exception e) {
            log.error("Erro ao serializar e publicar evento de transação: {}", transaction.getId(), e);
            throw new RuntimeException("Erro ao publicar transação no Kafka: " + e.getMessage(), e);
        }
    }
}
