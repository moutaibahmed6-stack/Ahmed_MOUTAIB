# Atelier 2 — Architecture micro-services et Angular

Spring Boot • Eureka • Spring Cloud Gateway • OpenFeign • Config Server • Angular

Ce dossier présente le code source du travail pratique et les preuves visuelles des tests effectués.

## Objectif

Mettre en place une application de gestion commerciale distribuée : micro-services **clients**, **produits** et **factures**, communication interne via **OpenFeign**, découverte avec **Eureka**, routage avec **Spring Cloud Gateway**, configuration centralisée, et interface **Angular**.

## Architecture et services

| Service | Port | Rôle |
|---|---:|---|
| Discovery Service | 8761 | Registre Eureka |
| Config Service | 9999 | Configuration depuis un dépôt Git local |
| Customer Service | 8081 | API clients |
| Inventory Service | 8082 | API produits |
| Billing Service | 8083 | Factures et accès clients/produits via OpenFeign |
| Gateway Service | 8888 | Point d’entrée et routage |
| Angular | 4200 | Interface web |

## Comment lancer le projet

1. Ouvrir les projets Java dans IntelliJ IDEA avec **Java 17**.
2. Démarrer : **Config Service**, **Discovery Service**, **Customer Service**, **Inventory Service**, **Billing Service**, puis **Gateway Service**.
3. Dans `Code_Source/microservices-frontend`, installer les dépendances avec `npm install` si nécessaire.
4. Lancer l’interface : `ng serve --proxy-config src/proxy.conf.json --open`.
5. Ouvrir `http://localhost:4200`.

> Attention : `config-service` utilise un chemin vers un dépôt Git local. Adapter ce chemin à l’ordinateur qui exécute le projet. Les données de démonstration H2 en mémoire peuvent se réinitialiser au redémarrage.

## Résultats observés

- **3 clients** et **3 produits** affichés dans Angular.
- **2 factures**, pour un montant total de **17 600 DH**.
- Tests du routage statique/dynamique Gateway, enregistrement Eureka, facture via OpenFeign et configuration distante.
- Création d’une deuxième facture depuis l’interface Angular.

## Captures d’écran et descriptions

**24 captures** sont incluses dans le dossier [`captures/`](./captures/). Chaque image ci-dessous correspond à une étape ou à un test du projet.

### 1. Services clients et produits

**Customer Service : liste initiale des clients via 8081**

![Customer Service : liste initiale des clients via 8081](<captures/01_customer_service_get_clients.png>)


**Inventory Service : catalogue des produits via 8082**

![Inventory Service : catalogue des produits via 8082](<captures/02_inventory_service_get_products.png>)


### 2. Gateway et Eureka

**Gateway : route statique clients**

![Gateway : route statique clients](<captures/03_gateway_routage_statique_customers_8888.png>)


**Gateway : route statique produits**

![Gateway : route statique produits](<captures/04_gateway_routage_statique_products_8888.png>)


**Gateway démarrée dans IntelliJ**

![Gateway démarrée dans IntelliJ](<captures/05_gateway_service_intellij_demarrage.png>)


**Tableau de bord Eureka**

![Tableau de bord Eureka](<captures/06_eureka_discovery_dashboard_8761.png>)


**Enregistrement Customer Service dans Eureka**

![Enregistrement Customer Service dans Eureka](<captures/07_customer_service_eureka_UP_8081.png>)


**Trois services UP dans Eureka**

![Trois services UP dans Eureka](<captures/08_eureka_trois_services_UP_8081_8082_8888.png>)


**Gateway : route dynamique Customer Service**

![Gateway : route dynamique Customer Service](<captures/09_gateway_routage_dynamique_customer_service.png>)


**Gateway : route dynamique Inventory Service**

![Gateway : route dynamique Inventory Service](<captures/10_gateway_routage_dynamique_inventory_service.png>)


### 3. Billing Service

**Billing Service démarré dans IntelliJ**

![Billing Service démarré dans IntelliJ](<captures/11_billing_service_intellij_demarrage.png>)


**Facture n°1 via Billing Service : 8 800 DH**

![Facture n°1 via Billing Service : 8 800 DH](<captures/12_billing_service_facture_1_8800.png>)


**Facture n°1 via Gateway : 8 800 DH**

![Facture n°1 via Gateway : 8 800 DH](<captures/13_billing_service_via_gateway_8800.png>)


### 4. Config Server

**Config Server : configuration customer-service via Git**

![Config Server : configuration customer-service via Git](<captures/14_config_service_reponse_customer_service_9999.png>)


**Customer Service /config-test : propriétés du Config Server chargées**

![Customer Service /config-test : propriétés du Config Server chargées](<captures/15_config_client_lit_config_centralisee.png>)


### 5. Interface Angular et tests

**Création de l’application Angular et installation réussie**

![Création de l’application Angular et installation réussie](<captures/16_angular_cli_creation_reussie.png>)


**Page Angular initiale, serveur localhost:4200**

![Page Angular initiale, serveur localhost:4200](<captures/17_angular_page_initiale_4200.png>)


**Eureka : quatre applications métiers/gateway déclarées UP**

![Eureka : quatre applications métiers/gateway déclarées UP](<captures/18_eureka_quatre_services_UP.png>)


**Route dynamique /customer-service/customers via Gateway**

![Route dynamique /customer-service/customers via Gateway](<captures/19_gateway_clients_dynamique_8888.png>)


**Proxy Angular : /customer-service/customers sur localhost:4200**

![Proxy Angular : /customer-service/customers sur localhost:4200](<captures/20_angular_proxy_clients_4200.png>)


**Angular tableau de bord : 3 clients, 3 produits, 1 facture**

![Angular tableau de bord : 3 clients, 3 produits, 1 facture](<captures/21_angular_dashboard_3_3_1_8800.png>)


**Angular : factures n°1 et n°2, détail de la nouvelle facture et total 17 600 DH**

![Angular : factures n°1 et n°2, détail de la nouvelle facture et total 17 600 DH](<captures/22_angular_deux_factures_17600.png>)


**Angular page clients : Ahmed, Salma et Yassine**

![Angular page clients : Ahmed, Salma et Yassine](<captures/23_angular_clients_3.png>)


**Angular page produits : ordinateur portable, imprimante et souris**

![Angular page produits : ordinateur portable, imprimante et souris](<captures/24_angular_produits_3.png>)


## Organisation du dossier

```text
Activite_2_Microservices/
├── README.md
├── captures/
│   └── ... captures de démonstration
└── Code_Source/  ← ajouter ici les projets du PC
```

> **Important :** ce pack documentaire n’inclut pas les sources Java/Angular de ton ordinateur. Il faut conserver le vrai dossier `Code_Source` dans le dépôt GitHub.
