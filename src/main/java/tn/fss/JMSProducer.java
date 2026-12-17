package tn.fss;
import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.*;
public class JMSProducer {
    public static void main(String[] args) throws Exception {
        // ConnectionFactory : protocole TCP + IP du broker + port
        ConnectionFactory factory = new ActiveMQConnectionFactory("tcp://localhost:61616");

        // Connexion + démarrage
        Connection connection = factory.createConnection();
        connection.start();

        // Session transactionnelle, AUTO_ACKNOWLEDGE
        Session session = connection.createSession(true, Session.AUTO_ACKNOWLEDGE);

        // Destination : Topic (le même nom que dans le consumer)
        Topic topic = session.createTopic("TP7.TOPIC");

        // MessageProducer non persistant
        MessageProducer producer = session.createProducer(topic);
        producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);

        // Création et envoi du message
        TextMessage message = session.createTextMessage("Hello World! From: Hiba Allah Omri");
        producer.send(message);

        // Obligatoire car la session est transactionnelle
        session.commit();
        System.out.println("Message envoyé : " + message.getText());

        // Fermeture
        session.close();
        connection.close();
    }
}
