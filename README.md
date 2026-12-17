# TP 7 : Système distribué asynchrone — JMS avec ActiveMQ

**Faculté des Sciences de Sfax – Département d'Informatique et des Communications**

**Matière :** Développement d'applications réparties

**Auditoire :** LSI 3

**Année universitaire :** 2026 – 2027

**Étudiante :** Hiba Allah Omri

---

## Objectif

Mettre en œuvre une communication **asynchrone** entre applications Java avec **JMS** (Java Message Service) et le broker **Apache ActiveMQ**, selon le modèle **publish/subscribe** (Topic) :

- un broker ActiveMQ **embarqué**, démarré depuis une application Java (`EmbededActiveMQ`) ;
- un **producteur** (`JMSProducer`) qui publie un message sur un Topic ;
- un **consommateur** (`JMSConsumer`) qui reçoit ce message de façon asynchrone grâce à un `MessageListener`.

## Environnement

- JDK 11 ou plus (ActiveMQ 5.19 nécessite Java 11)
- Maven
- ActiveMQ 5.19.1 (dépendances Maven)
- IntelliJ IDEA
- Git / GitHub

---

## Architecture

```mermaid
flowchart LR
    P["JMSProducer<br/>(éditeur)"] -- "publie<br/>Hello World! From: Hiba Allah Omri" --> T

    subgraph B["Broker ActiveMQ embarqué — tcp://0.0.0.0:61616"]
        T[["Topic<br/>TP7.TOPIC"]]
    end

    T -- "diffuse" --> C1["JMSConsumer<br/>(abonné)"]
    T -. "diffuse aussi à<br/>tout autre abonné" .-> C2["Autre consumer"]
```

### Déroulement

```mermaid
sequenceDiagram
    participant Broker as EmbededActiveMQ
    participant Consumer as JMSConsumer
    participant Producer as JMSProducer

    Broker->>Broker: start() sur le port 61616
    Consumer->>Broker: connexion + abonnement au Topic TP7.TOPIC
    Note over Consumer: MessageListener en attente
    Producer->>Broker: connexion + send(TextMessage)
    Producer->>Broker: session.commit()
    Broker-->>Consumer: livraison du message
    Consumer->>Consumer: onMessage() affiche le texte
    Producer->>Broker: session.close() + connection.close()
```

## Structure du projet

```
TP7_JMS/
├── pom.xml                               # dépendances ActiveMQ et SLF4J
└── src/main/java/tn/fss/
    ├── EmbededActiveMQ.java              # broker embarqué
    ├── JMSProducer.java                  # producteur (publie sur le Topic)
    └── JMSConsumer.java                  # consommateur (MessageListener)
```

---

## Étape 1 : Préparation de l'espace de travail

Création du répertoire `HibaAllahOmri_LSI3_DevAppReparties`, utilisé comme workspace.

## Étape 2 : Configuration du projet

### 2.1 Projet Maven et dépendances

Le projet `TP7_JMS` est un projet **Maven**. Les JAR d'ActiveMQ sont téléchargés automatiquement grâce au fichier `pom.xml` :

| Dépendance | Rôle |
|---|---|
| `activemq-client` 5.19.1 | `ActiveMQConnectionFactory` et API `javax.jms` (Producer / Consumer) |
| `activemq-broker` 5.19.1 | classe `BrokerService`, pour le broker embarqué |
| `slf4j-simple` 2.0.9 | journalisation (évite l'avertissement SLF4J) |

### 2.2 Broker embarqué : `EmbededActiveMQ`

```java
BrokerService broker = new BrokerService();
broker.setPersistent(false);
broker.addConnector("tcp://0.0.0.0:61616");
broker.start();
```

- `BrokerService` représente le broker ActiveMQ ;
- le connecteur `tcp://0.0.0.0:61616` fait écouter le broker sur **toutes les interfaces**, port **61616** ;
- `start()` démarre le broker, et `waitUntilStopped()` le garde actif.

## Étape 3 : Producteur JMS : `JMSProducer`

1. `ActiveMQConnectionFactory("tcp://localhost:61616")` : URL du broker (protocole TCP, adresse, port) ;
2. `createConnection()` puis `start()` ;
3. `createSession(true, Session.AUTO_ACKNOWLEDGE)` : session **transactionnelle** ;
4. `createTopic("TP7.TOPIC")` : destination ;
5. `createProducer(topic)` avec `DeliveryMode.NON_PERSISTENT` ;
6. création et envoi d'un `TextMessage` : `Hello World! From: Hiba Allah Omri` ;
7. `session.commit()` : obligatoire, car la session est transactionnelle (sans commit, le message n'est jamais livré) ;
8. `session.close()` puis `connection.close()`.

## Étape 4 : Consommateur JMS : `JMSConsumer`

1. `ActiveMQConnectionFactory("tcp://localhost:61616")` ;
2. `createConnection()` ;
3. `createSession(false, Session.AUTO_ACKNOWLEDGE)` ;
4. `createTopic("TP7.TOPIC")` : même nom que côté producteur ;
5. `createConsumer(topic)` ;
6. `setMessageListener(...)` : réception **asynchrone**, la méthode `onMessage()` est appelée dès qu'un message arrive ;
7. `connection.start()` : début de la réception.

---

## Étape 5 : Exécution

L'ordre de lancement est important :

1. **`EmbededActiveMQ`** : démarre le broker ;
2. **`JMSConsumer`** : s'abonne au Topic et attend ;
3. **`JMSProducer`** : publie le message.

Avec un **Topic**, seuls les abonnés **déjà connectés** reçoivent le message : c'est pour cela que le consumer doit être lancé avant le producer.

### Sorties attendues

Broker :
```
Broker ActiveMQ démarré sur tcp://0.0.0.0:61616
```

Consumer :
```
Consumer en attente de messages sur le topic TP7.TOPIC ...
Message reçu : Hello World! From: Hiba Allah Omri
```

Producer :
```
Message envoyé : Hello World! From: Hiba Allah Omri
```

---

## Synthèse

| Notion | Dans ce TP |
|---|---|
| Middleware orienté messages | ActiveMQ joue le rôle d'intermédiaire entre producteur et consommateur |
| Asynchronisme | le producteur envoie puis se ferme, sans attendre le consommateur |
| Publish/Subscribe | le Topic diffuse chaque message à **tous** les abonnés connectés |
| Découplage | producteur et consommateur ne se connaissent pas, ils partagent seulement le nom du Topic |
| Transaction | côté producteur, l'envoi n'est validé qu'au `commit()` |
| Non persistance | le message n'est pas stocké sur disque (`NON_PERSISTENT`) |

## Conclusion

Ce TP montre l'intérêt des intergiciels orientés messages : grâce au broker ActiveMQ, les applications communiquent de façon **asynchrone** et **découplée**. Le modèle publish/subscribe permet de diffuser un même message à plusieurs consommateurs, ce qui facilite l'ajout de nouveaux abonnés sans modifier le producteur.
