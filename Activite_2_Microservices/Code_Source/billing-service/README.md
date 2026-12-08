# Billing Service — Projet Activite 2

Application Spring Boot 3.5.16 / Java 17 / Spring Cloud 2025.0.3.

## Demarrage

1. Demarrer discovery-service (8761), customer-service (8081), inventory-service (8082), gateway-service (8888).
2. Ouvrir ce dossier comme projet Maven dans IntelliJ IDEA.
3. Verifier que le JDK 17 est selectionne, recharger Maven, lancer BillingServiceApplication.
4. Tester `http://localhost:8083/bills/1` puis `http://localhost:8888/billing-service/bills/1`.

## Exemple de creation de facture (Postman)

POST `http://localhost:8083/bills`, Body raw JSON:

```json
{
  "customerId": 2,
  "items": [
    {"productId": 2, "quantity": 1},
    {"productId": 3, "quantity": 3}
  ]
}
```

Total attendu : 2650.00. Les factures sont dans une base H2 en memoire.
Le stock n'est pas decremente dans inventory-service ; c'est un exercice d'integration de microservices.
