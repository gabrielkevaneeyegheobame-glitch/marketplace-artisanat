# Marketplace de l'artisanat gabonais

Projet Spring Boot, INPTIC Licence 2 Génie Informatique, module « Framework Java » (thème 13).

Place de marché multi-vendeurs : catalogue, panier, commande scindée par vendeur, paiement simulé,
suivi des statuts, avis après livraison, commission de 10 % pour la plateforme.

## Prérequis
- Java 17 ou plus
- Maven (inclus dans Eclipse)
- MySQL 8 démarré (XAMPP : bouton Start sur MySQL)
- Plugin Lombok installé dans Eclipse

## Lancer
1. Eclipse : File > Import > Maven > Existing Maven Projects, choisir ce dossier.
2. Si le projet existait déjà : clic droit > Maven > Update Project (cocher Force Update).
3. Si MySQL a un mot de passe : définir les variables d'environnement `DB_USER` et `DB_PASSWORD`
   (Run Configurations > Environment). Sinon `root` sans mot de passe fonctionne.
4. Clic droit sur `MarketplaceApplication.java` > Run As > Java Application.
5. Ouvrir http://localhost:8080

La base `marketplace_artisanat` et ses tables sont créées automatiquement. Les données de
démonstration sont insérées au premier démarrage uniquement.

## Comptes de test (mot de passe : Test1234)
| Rôle | E-mail |
|---|---|
| Administrateur | admin@marketplace.ga |
| Vendeur 1 (Atelier Ndong) | ndong@marketplace.ga |
| Vendeur 2 (Tissages et Perles Mba) | mba@marketplace.ga |
| Acheteur | client@marketplace.ga |

## Scénario de démonstration conseillé
1. Acheteur : ajouter un produit de chaque boutique au panier, payer (simulation).
2. La commande est scindée en deux sous-commandes (une par vendeur) avec commission de 10 %.
3. Vendeur : « Commandes reçues », passer la sous-commande à Expédiée puis Livrée.
4. Acheteur : « Mes commandes », cliquer sur le produit livré, donner un avis.
5. Administrateur : tableau de bord, utilisateurs, catégories, journal des actions.

## Fonctionnalités du sujet
| Code | Fonctionnalité | Où |
|---|---|---|
| F1 | Inscription vendeurs et acheteurs | `/inscription` |
| F2 | Catalogue avec images | `/produits`, espace vendeur (upload) |
| F3 | Panier et commande | `/panier` |
| F4 | Paiement simulé | `/panier` (Airtel Money, Moov Money, carte) |
| F5 | Suivi des statuts | `/commandes`, `/vendeur/commandes` |
| F6 | Avis et notes | fiche produit |
| F7 | Stock par vendeur | `/vendeur/produits` |
| F8 | Commissions | tableaux de bord vendeur et admin |
| R1 | Commande scindée par vendeur | `CommandeService.passerCommande` |
| R2 | Avis seulement après livraison | `AvisService.ajouter` |
| R3 | Commission de 10 % | `marketplace.commission-taux` |

Socle commun : rôles et BCrypt (S1), CRUD (S2), recherche/tri/pagination (S3), validation en français (S4),
`@ControllerAdvice` et page d'erreur (S5), `@Transactional` (S6), tableaux de bord (S7), journal (S8).

## Architecture
```
config/      sécurité, ressources statiques, données de démonstration
controller/  Auth, Catalogue, Panier, Commande, Vendeur, Admin
dto/         formulaires et statistiques
entity/      entités JPA
exception/   exceptions métier et @ControllerAdvice
repository/  Spring Data JPA
service/     logique métier
util/        outils (pagination)
```

## Tests
Clic droit sur le projet > Run As > JUnit Test (ou `mvn test`). Les tests unitaires (JUnit 5, Mockito)
couvrent la scission des commandes, la commission, le stock, les statuts et les avis.

## Dossier des images
Les images envoyées par les vendeurs sont enregistrées dans `uploads/` (modifiable dans `application.properties`).
