package com.s21.devops.sample.bookingservice.Statistics;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.s21.devops.sample.bookingservice.Communication.BookingStatisticsMessage;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class QueueProducer {
    @Value("${fanout.exchange}")
    private String fanoutExchange;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private ObjectMapper objectMapper = new ObjectMapper();

    // Metrika 1: RabbitMQ ga yuborilgan xabarlar
    private final Counter messagesSentCounter;

    // Metrika 2: RabbitMQ da qayta ishlangan xabarlar
    private final Counter messagesProcessedCounter;

    // MeterRegistry - Micrometer ning asosiy registri
    public QueueProducer(MeterRegistry meterRegistry) {
        this.messagesSentCounter = Counter.builder("rabbitmq.messages.sent")
                .description("Number of messages sent to RabbitMQ")
                .register(meterRegistry);

        this.messagesProcessedCounter = Counter.builder("rabbitmq.messages.processed")
                .description("Number of messages processed in RabbitMQ")
                .register(meterRegistry);
    }

    public void putStatistics(BookingStatisticsMessage bookingStatisticsMessage) throws JsonProcessingException {
        System.out.println("Sending message...");
        rabbitTemplate.setExchange(fanoutExchange);
        rabbitTemplate.convertAndSend(objectMapper.writeValueAsString(bookingStatisticsMessage));

        // Xabar yuborilganda hisoblagich +1
        messagesSentCounter.increment();
        // Xabar muvaffaqiyatli yuborilganda qayta ishlangan deb hisoblaymiz
        messagesProcessedCounter.increment();

        System.out.println("Message was sent successfully!");
    }
}
