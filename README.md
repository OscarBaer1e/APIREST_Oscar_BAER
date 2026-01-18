# API REST – Système de gestion de bibliothèque numérique

**Projet réalisé par Oscar BAER**

## Présentation générale

Ce projet consiste en une API REST développée avec **Spring Boot**, destinée à la gestion d'une bibliothèque numérique.
Elle permet de manipuler des **livres** et des **auteurs**, en proposant l'ensemble des opérations CRUD classiques ainsi que des endpoints supplémentaires dédiés à l'analyse et aux statistiques.

L'application repose sur une architecture **MVC claire et structurée**, favorisant la maintenabilité, l'évolutivité et la séparation des responsabilités.

---

## Organisation et architecture du projet

L'API est organisée selon le modèle MVC (Model – View – Controller), avec des couches bien distinctes :

```
Apirest/
├── controller/         # Contrôleurs REST exposant les endpoints
│   ├── AuthorController.java
│   ├── BookController.java
│   └── StatsController.java
├── service/            # Logique métier et règles de gestion
│   ├── AuthorService.java
│   ├── BookService.java
│   └── StatsService.java
├── repository/         # Accès aux données via Spring Data JPA
│   ├── AuthorRepository.java
│   └── BookRepository.java
├── domain/             # Entités JPA
│   ├── Author.java
│   ├── Book.java
│   └── Category.java   # Enumération des catégories
├── dto/                # Objets de transfert de données (DTO)
│   ├── AuthorDTO.java
│   └── BookDTO.java
├── exception/          # Gestion globale et centralisée des erreurs
│   └── ApiExceptionHandler.java
└── spec/               # Spécifications pour les recherches avancées
    └── BookSpecifications.java
```

Cette structure permet de séparer clairement la persistance, la logique métier et l'exposition des données via l'API.

---

## Modèle de données

### Entité Author

Représente un auteur dans la bibliothèque.

* `id` : Long – identifiant unique généré automatiquement
* `firstName` : String – prénom (obligatoire)
* `lastName` : String – nom de famille (obligatoire)
* `birthYear` : Integer – année de naissance

---

### Entité Book

Représente un livre associé à un auteur.

* `id` : Long – identifiant unique auto-généré
* `title` : String – titre du livre (obligatoire)
* `isbn` : String – numéro ISBN unique (obligatoire, format ISBN-10 ou ISBN-13)
* `year` : Integer – année de publication
* `category` : Enum – catégorie du livre
* `author` : Author – relation ManyToOne avec un auteur

---

## Installation et démarrage de l'application

### Prérequis techniques

Avant de lancer le projet, assurez-vous de disposer des outils suivants :

* **Java 21** ou version ultérieure
* **Maven 3.6+**
* **MySQL** ou **MariaDB**

---

### Étape 1 – Récupération du projet

Se placer dans le répertoire du projet :

```bash
cd Apirest/Apirest/Apirest
```

---

### Étape 2 – Configuration de la base de données

Créer une base de données MySQL :

```sql
CREATE DATABASE apirestdb;
```

Configurer ensuite le fichier `application.properties` :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/apirestdb
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
server.port=8080
```

---

### Étape 3 – Compilation et exécution

**Via Maven :**

```bash
mvn clean install
mvn spring-boot:run
```

**Ou via le wrapper Maven :**

```bash
./mvnw spring-boot:run
# Sous Windows
mvnw.cmd spring-boot:run
```

L'API sera accessible à l'adresse suivante : **http://localhost:8080**

---

## Endpoints exposés par l'API

### Gestion des auteurs (`/authors`)

| Méthode | URL           | Fonction                               |
| ------- | ------------- | -------------------------------------- |
| GET     | /authors      | Retourne la liste des auteurs          |
| GET     | /authors/{id} | Récupère un auteur par son identifiant |
| POST    | /authors      | Ajoute un nouvel auteur                |
| PUT     | /authors/{id} | Met à jour un auteur existant          |
| DELETE  | /authors/{id} | Supprime un auteur                     |

#### Exemples

**Création d'un auteur**

```http
POST http://localhost:8080/authors
Content-Type: application/json

{
  "firstName": "Victor",
  "lastName": "Hugo",
  "birthYear": 1802
}
```

**Liste de tous les auteurs**

```http
GET http://localhost:8080/authors
```

---

### Gestion des livres (`/books`)

| Méthode | URL         | Fonction                                    |
| ------- | ----------- | ------------------------------------------- |
| GET     | /books      | Liste des livres avec filtres et pagination |
| GET     | /books/{id} | Détail d'un livre                           |
| POST    | /books      | Ajout d'un livre                            |
| PUT     | /books/{id} | Modification d'un livre                     |
| DELETE  | /books/{id} | Suppression d'un livre                      |

#### Paramètres de recherche disponibles

* `title` : recherche par titre (partielle)
* `authorId` : filtrage par auteur
* `category` : catégorie du livre
* `yearFrom` / `yearTo` : plage d'années
* `page` : numéro de page (défaut : 0)
* `size` : nombre d'éléments par page (défaut : 10)
* `sort` : tri (`champ,direction`)

#### Exemples

**Ajout d'un livre**

```http
POST http://localhost:8080/books
Content-Type: application/json

{
  "title": "Les Misérables",
  "isbn": "978-2-07-036012-8",
  "year": 1862,
  "category": "NOVEL",
  "authorId": 1
}
```

**Recherche de livres**

```http
GET http://localhost:8080/books?title=Misérables&category=NOVEL&page=0&size=10
```

---

### Statistiques (`/stats`)

| Méthode | Endpoint                  | Description                                 |
| ------- | ------------------------- | ------------------------------------------- |
| GET     | /stats/books-per-category | Nombre de livres par catégorie              |
| GET     | /stats/top-authors        | Classement des auteurs les plus prolifiques |

#### Exemples

**Livres par catégorie**

```http
GET http://localhost:8080/stats/books-per-category
```

**Top auteurs**

```http
GET http://localhost:8080/stats/top-authors?limit=3
```

---

## Catégories disponibles

L'énumération `Category` propose les valeurs suivantes :

* `NOVEL` – Roman
* `ESSAY` – Essai
* `POETRY` – Poésie
* `OTHER` – Autres

---

## Gestion des erreurs et exceptions

L'API intègre une gestion centralisée des erreurs via `ApiExceptionHandler` :

* **404** – Ressource inexistante
* **409** – Conflit (ISBN déjà présent)
* **400** – Requête invalide

Les réponses d'erreur sont systématiquement retournées au format JSON.

---

## Tests et documentation

### Tests avec Postman

Une collection Postman peut être créée pour tester facilement tous les endpoints :

1. Créer une collection « Bibliothèque API »
2. Ajouter les requêtes correspondantes
3. Définir la variable `baseUrl = http://localhost:8080`

### Documentation Swagger / OpenAPI

L'API dispose d'une documentation interactive accessible à l'adresse :
**http://localhost:8080/swagger-ui.html**

---

## Auteur du projet

**Oscar BAER**

---

## Technologies et outils utilisés

* Spring Boot 3.5.7
* Spring Data JPA
* MySQL
* Maven
* Java 21
* SpringDoc OpenAPI (Swagger)
