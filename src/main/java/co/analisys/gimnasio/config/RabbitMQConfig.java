package co.analisys.gimnasio.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableRabbit
public class RabbitMQConfig {
    
    public static final String PAGOS_EXCHANGE = "pagos-exchange";
    public static final String PAGOS_QUEUE = "pagos-queue";
    public static final String PAGOS_DLQ = "pagos-dlq";
    public static final String PAGOS_ROUTING_KEY = "pago.procesar";
    
    @Bean
    public Queue pagosQueue() {
        return QueueBuilder.durable(PAGOS_QUEUE)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", PAGOS_DLQ)
                .withArgument("x-message-ttl", 60000)
                .withArgument("x-max-retries", 3)
                .build();
    }
    
    @Bean
    public Queue pagosDLQ() {
        return QueueBuilder.durable(PAGOS_DLQ).build();
    }
    
    @Bean
    public DirectExchange pagosExchange() {
        return new DirectExchange(PAGOS_EXCHANGE);
    }
    
    @Bean
    public Binding pagosBinding() {
        return BindingBuilder.bind(pagosQueue())
                .to(pagosExchange())
                .with(PAGOS_ROUTING_KEY);
    }
    
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter());
        return factory;
    }
} 