# API REST – Système de gestion de bibliothèque numérique

**Projet réalisé par Oscar BAER**

## Présentation

API REST développée avec **Spring Boot** pour gérer une bibliothèque numérique (livres et auteurs). Architecture MVC avec opérations CRUD complètes et endpoints de statistiques.

---

## Architecture

```
Apirest/
├── controller/         # Contrôleurs REST
│   ├── AuthorController.java
│   ├── BookController.java
│   └── StatsController.java
├── service/            # Logique métier
│   ├── AuthorService.java
│   ├── BookService.java
│   └── StatsService.java
├── repository/         # Accès aux données (Spring Data JPA)
│   ├── AuthorRepository.java
│   └── BookRepository.java
├── domain/             # Entités JPA
│   ├── Author.java
│   ├── Book.java
│   └── Category.java
├── dto/                # Data Transfer Objects
│   ├── AuthorDTO.java
│   └── BookDTO.java
├── exception/          # Gestion des erreurs
│   └── ApiExceptionHandler.java
└── spec/               # Spécifications pour recherches
    └── BookSpecifications.java
```

---

## Modèle de données

### Author
* `id` : Long (auto-généré)
* `firstName` : String (obligatoire)
* `lastName` : String (obligatoire)
* `birthYear` : Integer

### Book
* `id` : Long (auto-généré)
* `title` : String (obligatoire)
* `isbn` : String (unique, obligatoire, ISBN-10 ou ISBN-13)
* `year` : Integer
* `category` : Enum (NOVEL, ESSAY, POETRY, OTHER)
* `author` : Author (ManyToOne)

---

## Installation

### Prérequis
* Java 21+
* Maven 3.6+
* MySQL ou MariaDB

### Configuration

1. Créer la base de données :
```sql
CREATE DATABASE apirestdb;
```

2. Configurer `application.properties` :
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/apirestdb
spring.datasource.username=root
spring.datasource.password=
spring.jpa.hibernate.ddl-auto=update
server.port=8080
```

3. Lancer l'application :
```bash
mvn spring-boot:run
# ou
mvnw.cmd spring-boot:run
```

API accessible sur **http://localhost:8080**

---

## Endpoints

### Auteurs (`/authors`)

| Méthode | URL           | Description         |
| ------- | ------------- | ------------------- |
| GET     | /authors      | Liste des auteurs   |
| GET     | /authors/{id} | Auteur par ID       |
| POST    | /authors      | Créer un auteur     |
| PUT     | /authors/{id} | Modifier un auteur  |
| DELETE  | /authors/{id} | Supprimer un auteur |

**Exemple création :**
```http
POST http://localhost:8080/authors
Content-Type: application/json

{
  "firstName": "Victor",
  "lastName": "Hugo",
  "birthYear": 1802
}
```

---

### Livres (`/books`)

| Méthode | URL         | Description              |
| ------- | ----------- | ------------------------ |
| GET     | /books      | Liste avec filtres       |
| GET     | /books/{id} | Détail d'un livre        |
| POST    | /books      | Créer un livre           |
| PUT     | /books/{id} | Modifier un livre        |
| DELETE  | /books/{id} | Supprimer un livre       |

**Paramètres de recherche :** `title`, `authorId`, `category`, `yearFrom`, `yearTo`, `page`, `size`, `sort`

**Exemple création :**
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

---

### Statistiques (`/stats`)

| Méthode | Endpoint                  | Description                    |
| ------- | ------------------------- | ------------------------------ |
| GET     | /stats/books-per-category | Nombre de livres par catégorie |
| GET     | /stats/top-authors        | Top auteurs                    |

---

## Catégories

* `NOVEL` – Roman
* `ESSAY` – Essai
* `POETRY` – Poésie
* `OTHER` – Autres

---

## Gestion des erreurs

Erreurs gérées via `ApiExceptionHandler` :
* **404** – Ressource inexistante
* **409** – ISBN déjà utilisé
* **400** – Données invalides

Réponses d'erreur au format JSON.

---

## Documentation

Swagger/OpenAPI disponible sur : **http://localhost:8080/swagger-ui.html**

---

## Auteur

**Oscar BAER**

---

## Technologies

* Spring Boot 3.5.7
* Spring Data JPA
* MySQL
* Maven
* Java 21
* SpringDoc OpenAPI (Swagger)
