package tn.fss;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;
public class JMSConsumer {
    public static void main(String[] args) throws Exception {
        // ConnectionFactory
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        // Connexion
        Connection connection = factory.createConnection();

        // Session (non transactionnelle, AUTO_ACKNOWLEDGE)
        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

        // Destination : Topic
        Topic topic = session.createTopic("TP7.TOPIC");

        // MessageConsumer
        MessageConsumer consumer = session.createConsumer(topic);

        // Listener pour la réception asynchrone
        consumer.setMessageListener(new MessageListener() {
            @Override
            public void onMessage(Message message) {
                try {
                    if (message instanceof TextMessage) {
                        TextMessage textMessage = (TextMessage) message;
                        System.out.println("Message reçu : " + textMessage.getText());
                    } else {
                        System.out.println("Message reçu : " + message);
                    }
                } catch (JMSException e) {
                    e.printStackTrace();
                }
            }
        });

        // Démarrage de la connexion
        connection.start();
        System.out.println("Consumer en attente de messages sur le topic TP7.TOPIC ...");

        // Garde le consumer actif
        Thread.sleep(Long.MAX_VALUE);
    }
}
