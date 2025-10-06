package com.rahibjafarov.productconsumer.event.consumer;

import com.rahibjafarov.productconsumer.config.RabbitConfig;
import com.rahibjafarov.productconsumer.event.model.Product;
import org.springframework.stereotype.Service;

import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;


@Service
public class ProductConsumer {

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void receiveMessage(String body, Message message, Channel channel) throws Exception {
        try {
            System.out.println("Qəbul edildi: " + body);
            ObjectMapper objectMapper = new ObjectMapper();
            var product = objectMapper.readValue(body, Product.class);

            var totalAmount = product.price().multiply(BigDecimal.valueOf(product.count()));
            System.out.println("Total amount: " + totalAmount);


            channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            System.out.println("Xəta baş verdi: " + e.getMessage());

            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        }
    }
}
