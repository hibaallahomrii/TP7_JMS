package tn.fss;
import org.apache.activemq.broker.BrokerService;
public class EmbededActiveMQ {
    public static void main(String[] args) throws Exception {
        // a. Création du broker
        BrokerService broker = new BrokerService();
        broker.setBrokerName("localhost");
        broker.setPersistent(false);   // pas de stockage sur disque
        broker.setUseJmx(false);

        // b. Connecteur TCP : écoute sur toutes les interfaces, port 61616
        broker.addConnector("tcp://0.0.0.0:61616");

        // c. Démarrage du broker
        broker.start();
        System.out.println("Broker ActiveMQ démarré sur tcp://0.0.0.0:61616");

        // Le broker reste actif jusqu'à l'arrêt du programme
        broker.waitUntilStopped();
    }
}
