# StockFlow — Gestion des stocks et des commandes

API REST Java 21 / Spring Boot 3 / Spring Data JPA / **MySQL**, with a lightweight inventory dashboard.
Projet final DevOps : Git, Docker, Kubernetes (Minikube).

## Fonctionnalités
- Fournisseurs et produits : CRUD complet, validation, recherche par nom / fournisseur
- Mouvements de stock : entrées (IN) et sorties (OUT), refus si stock insuffisant
- Commandes fournisseur : création, réception (met à jour le stock), annulation
- Alerte stock faible : `GET /api/products/low-stock` + log WARN

## Modèle de données
Supplier 1—N Product · Product 1—N StockMovement · Supplier 1—N PurchaseOrder N—1 Product

## 1. Lancer en local (MySQL Workbench)
1. Démarre MySQL (celui de Workbench, port 3306).
2. Définis le mot de passe de ton MySQL :
   - Windows PowerShell : `$env:DB_PASSWORD="ton_mot_de_passe"`
   - Linux/macOS : `export DB_PASSWORD=ton_mot_de_passe`
   - (par défaut : utilisateur `root`, base `stockflow` créée automatiquement)
3. `mvn spring-boot:run`
4. Dans Workbench : refresh -> base `stockflow` -> tables créées par Hibernate.

Tableau de bord : http://localhost:8080/

Swagger UI : http://localhost:8080/swagger-ui.html
Santé : http://localhost:8080/actuator/health

## 2. Tests
`mvn test` (utilise H2 en mémoire, pas besoin de MySQL)

## 3. Docker Compose
```
cp .env.example .env      # puis modifie les mots de passe
docker compose up --build
```

## 4. Kubernetes (Minikube)
Voir `kubernetes/README.md` (semaine 3).

## Endpoints principaux
| Méthode | URL | Rôle |
|---|---|---|
| GET/POST | /api/suppliers | lister / créer fournisseurs |
| GET/PUT/DELETE | /api/suppliers/{id} | consulter / modifier / supprimer |
| GET | /api/products?name=&supplierId= | recherche produits |
| GET | /api/products/low-stock | produits en alerte |
| POST/PUT/DELETE | /api/products[/{id}] | gérer produits |
| GET/POST | /api/stock-movements | historique / enregistrer IN-OUT |
| GET/POST | /api/orders | lister / créer commandes |
| PUT | /api/orders/{id}/receive | réceptionner (stock +) |
| PUT | /api/orders/{id}/cancel | annuler |

## 5. Organisation du dépôt Git

Le projet StockFlow utilise une stratégie de branches :

- `main` : version stable de l'application.
- `develop` : branche d'intégration.
- `feature/*` : branches dédiées aux fonctionnalités.

Les modifications sont intégrées via des Pull Requests
après vérification et revue du code.

## 6. Prérequis techniques

- Java JDK 21
- Apache Maven
- MySQL Server
- Git
- Docker et Docker Compose
- Minikube et kubectl
## Statut du projet

Statut : En intégration