# Vint

> Restez au présent.

Vint est une appli web de revente de vêtements d'occasion, inspirée de Vinted en version simplifiée.
Projet du cours Java JEE par **Pascal Crahay Boudou, Pacôme Gosselin et Justine Idrac**.

## Lancer le projet

Prérequis : Java 17 ou plus, Maven (ou le Maven intégré à IntelliJ).

```bash
mvn spring-boot:run
```

Puis ouvrir http://localhost:8080

Au premier lancement, si la base est vide, des données de démo sont créées (`DonneesInitiales`).
Comptes de démo (mot de passe `vint1234` pour tous) :

| Email | Rôle dans la démo |
|---|---|
| alex@vint.fr | a vendu un jean (commande livrée + avis reçu), a une commande en cours |
| camille@vint.fr | vendeuse (pulls, accessoires) |
| sami@vint.fr | vendeur, doit expédier la commande d'Alex |
| lea@vint.fr | a acheté le jean d'Alex et laissé un avis |

- Console H2 : http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/vintdb`, user `sa`, sans mot de passe)
- API REST : http://localhost:8080/api/v1/annonces (collection Bruno dans le dossier `bruno/`)

La base H2 est enregistrée dans `data/vintdb.mv.db` et est versionnée dans le repo.
Pour repartir de zéro : arrêter l'appli, supprimer `data/vintdb.mv.db`, relancer.

## Stack

- Spring Boot 3.5 (Spring MVC, Spring Data JPA / Hibernate)
- Thymeleaf (avec fragments)
- H2 embarquée en mode fichier
- Bootstrap 5 + Bootstrap Icons + notre CSS (`static/css/vint.css`)
- BCrypt (`spring-security-crypto`) pour hasher les mots de passe

## Architecture (MVC)

```
fr.vint
├── model        entités JPA + enums (Utilisateur, Profil, Annonce, Vetement, Panier, Commande, Avis)
├── repository   interfaces Spring Data (accès BDD)
├── dto          objets des formulaires (InscriptionDTO, ConnexionDTO, AnnonceForm...) + UtilisateurPublic
├── service      logique métier (règles, calculs, transactions)
├── controller   controllers des pages Thymeleaf
├── api          API REST /api/v1 (JSON)
├── config       config Spring (BCrypt, intercepteur de connexion, photos, données de démo)
└── exception    exceptions métier
```

Une requête suit toujours le même chemin : **controller → service → repository → BDD**, puis le controller
met les données dans le `Model` et renvoie le nom du template Thymeleaf.

## Entités et relations

| Relation | Où | Associer / dissocier dans l'appli |
|---|---|---|
| **1-1** Utilisateur ↔ Profil | `Utilisateur.profil` / `Profil.utilisateur` | page Paramètres |
| **1-1** Utilisateur ↔ Panier | `Panier.proprietaire` | créé à l'inscription |
| **1-1** Commande ↔ Avis | `Avis.commande` | formulaire d'avis sur une commande livrée |
| **1-N** Utilisateur → Annonce | `Annonce.vendeur` / `Utilisateur.annonces` | publier / supprimer une annonce |
| **1-N** Commande → Annonce | `Annonce.commande` / `Commande.annonces` | passer commande |
| **1-N** Utilisateur → Commande, Utilisateur → Avis | `Commande.acheteur`, `Avis.vendeur`... | |
| **N-N** Utilisateur ↔ Annonce (favoris) | table `favoris` | cœur sur les cartes |
| **N-N** Panier ↔ Annonce | table `panier_annonces` | ajouter / retirer du panier |

`Vetement` est un `@Embeddable` : ses colonnes sont rangées dans la table `annonces`.

## Logique métier

- **Paiement** : le panier est découpé en une commande par vendeur, 3,99 € de port par colis, les prix sont figés,
  les articles passent en `VENDUE` et sont retirés des paniers des autres utilisateurs. Tout est dans une transaction.
- **Règles du panier** : impossible d'acheter son propre article, un article vendu ou celui d'un vendeur en vacances.
- **Suivi de commande** : le vendeur fait avancer la commande (passée → en préparation → expédiée → livrée).
- **Avis** : seulement par l'acheteur, une fois la commande livrée, un seul par commande. La note moyenne du vendeur est recalculée.
- **Mode vacances** : masque les articles du vendeur de la boutique.
- **Annonces** : seul le vendeur peut modifier/supprimer, et plus du tout une fois vendue.

## API REST

| Méthode | URL | Description | Codes |
|---|---|---|---|
| GET | `/api/v1/annonces` | liste (option `?q=`) | 200 |
| GET | `/api/v1/annonces/{id}` | une annonce | 200, 404 |
| POST | `/api/v1/annonces` | création (`vendeurId` obligatoire) | 201, 400, 404 |
| PUT | `/api/v1/annonces/{id}` | modification | 200, 400, 404, 409 |
| DELETE | `/api/v1/annonces/{id}` | suppression | 204, 404, 409 |
| GET | `/api/v1/utilisateurs` | liste des utilisateurs (sans mot de passe) | 200 |

Pour tester : ouvrir le dossier `bruno/` dans Bruno, choisir l'environnement `local`, puis lancer les requêtes dans l'ordre.
