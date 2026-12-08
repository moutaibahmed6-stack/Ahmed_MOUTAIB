# Atelier 2 : Micro-services avec Spring Boot et Angular

Dans ce TP, j'ai construit une petite application de gestion commerciale découpée en plusieurs micro-services (clients, produits, factures), avec une interface Angular par-dessus. J'ai utilisé Eureka, Spring Cloud Gateway, OpenFeign et un Config Server.

Le dépôt contient le code et les captures que j'ai prises pendant les tests.

## Ce que je voulais faire

L'idée de départ était simple : avoir trois services métier qui tournent chacun de leur côté, et qui arrivent quand même à se parler. Le service de facturation va chercher le client et les produits chez les deux autres grâce à OpenFeign. Tout passe par une Gateway, et les services se retrouvent via Eureka. La configuration est stockée à part dans un dépôt Git local et récupérée par le Config Server. Enfin, Angular affiche le tout.

## Les services et leurs ports

| Service           | Port | Ce qu'il fait                                             |
| ----------------- | ---: | --------------------------------------------------------- |
| Discovery Service | 8761 | Registre Eureka                                           |
| Config Service    | 9999 | Donne la configuration à partir d'un dépôt Git local      |
| Customer Service  | 8081 | API des clients                                           |
| Inventory Service | 8082 | API des produits                                          |
| Billing Service   | 8083 | Gère les factures, appelle les deux autres avec OpenFeign |
| Gateway Service   | 8888 | Point d'entrée, redirige les requêtes                     |
| Angular           | 4200 | Interface web                                             |

## Lancer le projet, étape par étape

Suis les étapes dans l'ordre, sans en sauter. Chaque service a besoin du précédent pour bien démarrer.

### Avant de commencer

Il faut avoir installé sur l'ordinateur :

- **Java 17**
- **IntelliJ IDEA**
- **Node.js** (avec `npm`)
- **Angular CLI** (la commande `ng`). Si elle n'existe pas, on l'installe avec `npm install -g @angular/cli`

### Étape 1 : ouvrir les projets Java

1. Ouvre IntelliJ IDEA.
2. Ouvre chaque projet Java du dossier `Code_Source` : `config-service`, `discovery-service`, `customer-service`, `inventory-service`, `billing-service` et `gateway-service`.
3. Attends que IntelliJ finisse de charger Maven (la barre de progression en bas doit disparaître).
4. Vérifie que le projet utilise bien **Java 17**.

### Étape 2 : changer le chemin Git du Config Service

C'est l'étape qu'on oublie le plus souvent.

1. Ouvre le fichier `application.properties` (ou `application.yml`) du `config-service`.
2. Cherche la ligne qui contient le chemin vers le dépôt Git local. Ce chemin vient de mon ordinateur.
3. Remplace-le par le chemin du dépôt de configuration sur **ton** ordinateur.
4. Enregistre le fichier.

Si tu sautes cette étape, le Config Service ne trouvera pas les fichiers de configuration.

### Étape 3 : démarrer les services, un par un

Pour chaque service, clique sur le petit bouton vert (Run) dans IntelliJ, puis **attends que la console affiche que le service est démarré** avant de passer au suivant.

1. **Config Service** (port 9999)
2. **Discovery Service** (port 8761)
3. **Customer Service** (port 8081)
4. **Inventory Service** (port 8082)
5. **Billing Service** (port 8083)
6. **Gateway Service** (port 8888), toujours en dernier

### Étape 4 : vérifier avec Eureka

1. Ouvre ton navigateur.
2. Va sur `http://localhost:8761`.
3. Regarde la liste des applications enregistrées. Tes services doivent apparaître avec le statut **UP**.
4. Si un service manque, attends quelques secondes et recharge la page. S'il n'apparaît toujours pas, relance-le.

### Étape 5 : tester la Gateway

1. Dans le navigateur, va sur `http://localhost:8888/customer-service/customers`.
2. Tu dois voir la liste des clients.
3. Si ça marche, la Gateway fait bien son travail de routage.

### Étape 6 : préparer Angular

1. Ouvre un terminal (celui d'IntelliJ ou celui de ton ordinateur).
2. Va dans le dossier de l'interface :

   bash
   ```bash
   cd Code_Source/microservices-frontend
   ```
3. Installe les dépendances (à faire une seule fois) :

   bash
   ```bash
   npm install
   ```

### Étape 7 : lancer Angular

1. Toujours dans le même dossier, tape :

   bash
   ```bash
   ng serve --proxy-config src/proxy.conf.json --open
   ```
2. Attends que la compilation se termine.
3. Le navigateur s'ouvre tout seul. Sinon, va sur `http://localhost:4200`.

### Étape 8 : vérifier que tout marche

Sur `http://localhost:4200`, tu dois voir :

- 3 clients (Ahmed, Salma et Yassine)
- 3 produits (ordinateur portable, imprimante et souris)
- la facture n°1 de 8 800 DH

Tu peux ensuite créer une deuxième facture depuis l'interface. Le total passe alors à **17 600 DH**.

### Si ça ne marche pas

- **Un service ne démarre pas** : regarde si le service précédent est bien lancé, et si le port n'est pas déjà utilisé par autre chose.
- **Le Config Service renvoie une erreur** : le chemin Git de l'étape 2 est probablement faux.
- **Angular n'affiche rien** : vérifie que la Gateway tourne, et que tu as bien ajouté `--proxy-config src/proxy.conf.json` à la commande.
- **Les données ont disparu** : c'est normal. La base H2 est en mémoire, donc tout est effacé quand on redémarre un service.

## Ce que j'ai obtenu

- L'interface Angular affiche bien 3 clients et 3 produits.
- J'ai 2 factures au total, pour 17 600 DH.
- J'ai testé le routage de la Gateway (statique puis dynamique), l'enregistrement dans Eureka, la facture qui récupère ses infos via OpenFeign, et la configuration distante.
- J'ai aussi créé une deuxième facture directement depuis Angular, et elle s'est bien ajoutée.

## Captures d'écran

Il y a **24 captures** dans le dossier `captures/`. Je les ai rangées dans l'ordre où j'ai avancé sur le TP.

### 1. Services clients et produits

Pour commencer, je vérifie que les deux services répondent chacun sur leur port.

**Customer Service : liste initiale des clients via 8081**

![Customer Service : liste initiale des clients via 8081](captures/01_customer_service_get_clients.png)

**Inventory Service : catalogue des produits via 8082**

![Inventory Service : catalogue des produits via 8082](captures/02_inventory_service_get_products.png)

### 2. Gateway et Eureka

Ensuite je mets en place la Gateway. D'abord avec des routes écrites à la main (statiques), puis avec Eureka pour que les routes se fassent toutes seules (dynamiques).

**Gateway : route statique clients**

![Gateway : route statique clients](captures/03_gateway_routage_statique_customers_8888.png)

**Gateway : route statique produits**

![Gateway : route statique produits](captures/04_gateway_routage_statique_products_8888.png)

**Gateway démarrée dans IntelliJ**

![Gateway démarrée dans IntelliJ](captures/05_gateway_service_intellij_demarrage.png)

**Tableau de bord Eureka**

![Tableau de bord Eureka](captures/06_eureka_discovery_dashboard_8761.png)

**Enregistrement Customer Service dans Eureka**

![Enregistrement Customer Service dans Eureka](captures/07_customer_service_eureka_UP_8081.png)

**Trois services UP dans Eureka**

![Trois services UP dans Eureka](captures/08_eureka_trois_services_UP_8081_8082_8888.png)

**Gateway : route dynamique Customer Service**

![Gateway : route dynamique Customer Service](captures/09_gateway_routage_dynamique_customer_service.png)

**Gateway : route dynamique Inventory Service**

![Gateway : route dynamique Inventory Service](captures/10_gateway_routage_dynamique_inventory_service.png)

### 3. Billing Service

Là, c'est le service de facturation. La facture n°1 est calculée à partir des données du client et des produits, qu'il va chercher avec OpenFeign.

**Billing Service démarré dans IntelliJ**

![Billing Service démarré dans IntelliJ](captures/11_billing_service_intellij_demarrage.png)

**Facture n°1 via Billing Service : 8 800 DH**

![Facture n°1 via Billing Service : 8 800 DH](captures/12_billing_service_facture_1_8800.png)

**Facture n°1 via Gateway : 8 800 DH**

![Facture n°1 via Gateway : 8 800 DH](captures/13_billing_service_via_gateway_8800.png)

### 4. Config Server

Je teste la configuration centralisée : d'abord ce que renvoie le Config Server, puis la preuve que le Customer Service lit bien ces valeurs.

**Config Server : configuration customer-service via Git**

![Config Server : configuration customer-service via Git](captures/14_config_service_reponse_customer_service_9999.png)

**Customer Service /config-test : propriétés du Config Server chargées**

![Customer Service /config-test : propriétés du Config Server chargées](captures/15_config_client_lit_config_centralisee.png)

### 5. Interface Angular et tests

Pour finir, la partie Angular, avec le proxy qui renvoie les appels vers la Gateway.

**Création de l'application Angular et installation réussie**

![Création de l'application Angular et installation réussie](captures/16_angular_cli_creation_reussie.png)

**Page Angular initiale, serveur localhost:4200**

![Page Angular initiale, serveur localhost:4200](captures/17_angular_page_initiale_4200.png)

**Eureka : quatre applications métiers/gateway déclarées UP**

![Eureka : quatre applications métiers/gateway déclarées UP](captures/18_eureka_quatre_services_UP.png)

**Route dynamique /customer-service/customers via Gateway**

![Route dynamique /customer-service/customers via Gateway](captures/19_gateway_clients_dynamique_8888.png)

**Proxy Angular : /customer-service/customers sur localhost:4200**

![Proxy Angular : /customer-service/customers sur localhost:4200](captures/20_angular_proxy_clients_4200.png)

**Angular tableau de bord : 3 clients, 3 produits, 1 facture**

![Angular tableau de bord : 3 clients, 3 produits, 1 facture](captures/21_angular_dashboard_3_3_1_8800.png)

**Angular : factures n°1 et n°2, détail de la nouvelle facture et total 17 600 DH**

![Angular : factures n°1 et n°2, détail de la nouvelle facture et total 17 600 DH](captures/22_angular_deux_factures_17600.png)

**Angular page clients : Ahmed, Salma et Yassine**

![Angular page clients : Ahmed, Salma et Yassine](captures/23_angular_clients_3.png)

**Angular page produits : ordinateur portable, imprimante et souris**

![Angular page produits : ordinateur portable, imprimante et souris](captures/24_angular_produits_3.png)

## Organisation du dossier

text
```text
Activite_2_Microservices/
├── README.md
├── captures/
│   └── ... les captures du TP
└── Code_Source/  ← les projets Java et Angular
```

