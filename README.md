# Camrail - Gare de Douala

- Frontend : https://camrail-lafleur.duckdns.org
- Backend : https://camrail-lafleur.duckdns.org/api/sante
- Swagger : https://camrail-lafleur.duckdns.org/api/swagger-ui/index.html

Technologies : Angular, Spring Boot, PostgreSQL, Docker Compose, AWS EC2.

## Installation

1. Cloner le dépôt.
2. Créer un fichier `.env` à la racine avec les variables ci-dessous.
3. Lancer `docker compose up -d --build`.
4. Ouvrir http://localhost:8082

## Comptes de démonstration

- `admin@camrail.test` (ADMIN)
- `circulation@camrail.test` (CIRCULATION)
- Voyageur : créer un compte depuis le site.

Le mot de passe de démonstration est transmis séparément.

## Cas d'utilisation (fonctions réalisées)

```mermaid
flowchart LR
  V[Voyageur] --> A([Créer un compte et se connecter])
  V --> B([Réserver un siège])
  V --> C([Télécharger le code QR])
  V --> D([Annuler et suivre le remboursement])
  R[Responsable des circulations] --> E([Gérer gares, lignes et matériel])
  R --> F([Planifier les trains])
  M[Administrateur] --> G([Accepter ou refuser un remboursement])
```

## Classes et base de données

```mermaid
erDiagram
  GARE ||--o{ LIGNE : "depart ou arrivee"
  GARE ||--o{ QUAI : possede
  LIGNE ||--o{ TRONCON : decoupee
  LIGNE ||--o{ TRAJET : parcourue
  LOCOMOTIVE ||--o{ TRAJET : tracte
  CONDUCTEUR ||--o{ TRAJET : conduit
  TRAJET ||--o{ BILLET : vend
  UTILISATEUR ||--o{ BILLET : achete
  UTILISATEUR ||--o{ REMBOURSEMENT : demande
```

Photo d'accueil : Denisse Leon, Unsplash.

## Variables du fichier .env

- DB_PASSWORD
- DEMO_PASSWORD
