# Projet SOA : application e-commerce en microservices

Plateforme e-commerce découpée en microservices Spring Boot, avec découverte de services, configuration centralisée et passerelle API.

## Architecture

| Service | Rôle | Port |
| --- | --- | --- |
| config-server | Configuration centralisée (Spring Cloud Config, profil native) | 8888 |
| eureka-server | Découverte de services (Eureka) | 8761 |
| gateway | Passerelle API, point d'entrée unique | 8080 |
| customer-service | Gestion des clients | 8081 |
| order-service | Gestion des commandes, vérification du stock | 8082 |
| inventory-service | Gestion du stock et des réapprovisionnements en attente | 8083 |

Chaque microservice métier est autonome, avec ses propres tables. Order Service appelle Inventory Service par son nom logique via Eureka et le LoadBalancer

## Base de données MySQL

## Lancement

Java 21 et Maven requis. Importer les 6 projets comme projets Maven existants, puis lancer dans cet ordre, en attendant le message "Started ...Application" à chaque fois :

1. ConfigServerApplication
2. EurekaServerApplication
3. GatewayApplication
4. CustomerServiceApplication
5. OrderServiceApplication
6. InventoryServiceApplication

Au premier lancement, Hibernate crée les tables et les données initiales sont insérées : 2 clients, et 3 articles (clavier 10, souris 5, écran 0).

## API, via la passerelle http://localhost:8080

- GET /customers, GET /customers/{id}, POST /customers, PUT /customers/{id}, DELETE /customers/{id}
- GET /orders, GET /orders/{id}, POST /orders, PUT /orders/{id}, DELETE /orders/{id}
- GET /inventory/items, GET /inventory/items/{id}, POST /inventory/items, PUT /inventory/items/{id}, DELETE /inventory/items/{id}
- GET /inventory/items/{id}/check?quantity=, PUT /inventory/items/{id}/decrement?quantity=, PUT /inventory/items/{id}/restock?quantity=
- GET /inventory/pending, POST /inventory/pending, PUT /inventory/pending/{id}/resolve

Exemple de commande en stock :

```json
{"customerId":1,"items":[{"productId":1,"quantity":2,"unitPrice":79.99},{"productId":2,"quantity":1,"unitPrice":29.99}]}
```

Résultat : commande CONFIRMED, total 189.97, stock décrémenté. Une commande sur un article en rupture donne PENDING_REPLENISHMENT et crée une entrée dans /inventory/pending.
