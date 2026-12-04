package itu.s5.service;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.MessageProperties;

import itu.myframework.config.AppProperties;

@Service
public class QrCodeEventPublisher {
    private static final Gson GSON = new Gson();

    public void publishPatientCreated(Integer patientId) {
        publish("PATIENT_CREATED", patientId);
    }

    public void publishPatientDeleted(Integer patientId) {
        publish("PATIENT_DELETED", patientId);
    }

    private void publish(String event, Integer patientId) {
        String host = AppProperties.get("rabbitmq.host", "localhost");
        int port = Integer.parseInt(AppProperties.get("rabbitmq.port", "5762"));
        String username = AppProperties.get("rabbitmq.username");
        String password = AppProperties.get("rabbitmq.password");
        String vhost = AppProperties.get("rabbitmq.vhost");
        String queue = AppProperties.get("rabbitmq.queue");

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setPort(port);
        factory.setUsername(username);
        factory.setPassword(password);
        factory.setVirtualHost(vhost);

        String payload = GSON.toJson(Map.of(
                "event", event,
                "patientId", patientId));

        try (Connection connection = factory.newConnection();
                Channel channel = connection.createChannel()) {
            channel.queueDeclare(queue, true, false, false, null);

            channel.basicPublish(
                    "",
                    queue,
                    MessageProperties.PERSISTENT_TEXT_PLAIN,
                    payload.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            System.err.println(
                    "[RabbitMQ] Echec publication (" + event + ", patientId=" + patientId + ") :" + e.getMessage());
        }
    }
}
