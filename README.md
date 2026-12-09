# eBank — parties 1 et 2

Projet d’apprentissage construit avec Java 21, Spring Boot, Spring Cloud, Spring AI et le protocole MCP. Il regroupe la gestion des clients et des comptes, la découverte Eureka, une API Gateway, un assistant conversationnel et des connecteurs Discord et Telegram.

## Architecture

| Service | Port | Rôle |
| --- | ---: | --- |
| `discovery-service` | 8761 | Registre Eureka |
| `customer-service` | 8056 | CRUD clients, H2 et serveur MCP en lecture |
| `ebank-service` | 8057 | CRUD comptes, enrichissement client via OpenFeign, circuit breaker et serveur MCP en lecture |
| `gateway-service` | 9999 | Routage dynamique à partir des services enregistrés dans Eureka |
| `ebank-bot` | 8058 | Chat Spring AI, client MCP, mémoire de session, API REST, bots Discord et Telegram |

Les outils MCP sont en lecture seule. Le chatbot peut consulter les clients et les comptes, mais ne crée ni ne modifie de données bancaires.

## Prérequis

- JDK 21
- IntelliJ IDEA avec la prise en charge Maven
- Accès Internet pour récupérer les dépendances Maven
- Une clé d’un fournisseur compatible avec l’API OpenAI pour démarrer `ebank-bot`
- Facultatif : tokens Discord et Telegram si ces connecteurs sont activés

## Ouvrir dans IntelliJ

1. Ouvrir le dossier du dépôt dans IntelliJ.
2. Importer `pom.xml` comme projet Maven et attendre la résolution des dépendances.
3. Choisir le JDK 21 dans **Project Structure**.
4. Ajouter `OPENAI_API_KEY` à la configuration de lancement `ebank-bot`. Ne placez jamais de clé ou de token dans un fichier suivi par Git.
5. Lancer les services dans l’ordre indiqué ci-dessous.

Le dépôt inclut `mvnw.cmd` pour lancer les commandes Maven depuis PowerShell ou depuis l’outil Maven d’IntelliJ.

## Démarrer les services

Dans des fenêtres de terminal séparées, depuis la racine du dépôt :

```powershell
./mvnw.cmd -pl discovery-service spring-boot:run
./mvnw.cmd -pl customer-service spring-boot:run
./mvnw.cmd -pl ebank-service spring-boot:run
./mvnw.cmd -pl gateway-service spring-boot:run
./mvnw.cmd -pl ebank-bot spring-boot:run
```

Le bot démarre en dernier car il découvre les outils MCP exposés par les services clients et comptes. Les bases H2 des services métier sont en mémoire et leurs exemples se recréent au démarrage.

## Configuration des secrets

Depuis PowerShell, avant de lancer `ebank-bot` :

```powershell
$env:OPENAI_API_KEY = "votre-cle"
$env:OPENAI_MODEL = "gpt-4o-mini"
```

Pour Discord, configurer également `DISCORD_ENABLED=true` et `DISCORD_BOT_TOKEN`. Dans le portail développeur Discord, activer l’intent **Message Content** et donner au bot les droits nécessaires pour lire et envoyer des messages. Le bot répond aux messages privés et aux messages de serveur qui le mentionnent.

Pour Telegram, configurer `TELEGRAM_ENABLED=true` et `TELEGRAM_BOT_TOKEN`. Le bot utilise le long polling ; aucune URL webhook n’est requise.

Les connecteurs Discord et Telegram sont désactivés par défaut. Aucune clé ni aucun token n’est fourni par le dépôt.

## API

La Gateway génère les routes à partir des identifiants Eureka en minuscules :

- `GET http://localhost:9999/customer-service/customers`
- `GET http://localhost:9999/customer-service/customers/1`
- `POST http://localhost:9999/customer-service/customers`
- `GET http://localhost:9999/ebank-service/accounts`
- `GET http://localhost:9999/ebank-service/accounts/{id}`
- `POST http://localhost:9999/ebank-service/accounts`
- `GET http://localhost:9999/ebank-bot/chat?query=Quels%20sont%20les%20clients%20%3F&conversationId=demo`
- `POST http://localhost:9999/ebank-bot/chat` avec un JSON `{ "message": "Quels sont les comptes ?", "conversationId": "demo" }`

Les API Swagger sont disponibles sur les services métier à `/swagger-ui.html`. Eureka est accessible sur <http://localhost:8761>.

Les serveurs MCP utilisent Streamable HTTP sur `/mcp` et sont liés à `127.0.0.1` pour le développement local.
