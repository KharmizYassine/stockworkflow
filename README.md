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

## Prérequis techniques

- Java JDK 21
- Apache Maven
- MySQL Server et MySQL Workbench
- Git
- Docker et Docker Compose
- Minikube et kubectl

## Installation du projet

Cloner le dépôt GitHub :

```bash
git clone URL_DU_DEPOT
cd stockflow
```

Vérifier les versions de Java et Maven :

```bash
java -version
mvn -version
```

Compiler le projet :

```bash
mvn clean package
```

## Organisation des branches Git

- `main` : version stable du projet.
- `develop` : branche d'intégration.
- `feature/*` : branches de fonctionnalités.

Les modifications sont intégrées à travers des Pull Requests
après vérification du code.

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
## Statut du projet

Statut : En intégration