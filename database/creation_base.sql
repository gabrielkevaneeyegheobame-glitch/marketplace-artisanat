-- Script de creation de la base du projet Marketplace de l'artisanat gabonais (MySQL 8)
--
-- 1. Executer ce script (phpMyAdmin > SQL, ou : mysql -u root -p < database/creation_base.sql)
-- 2. Lancer l'application Spring Boot : Hibernate cree automatiquement toutes les tables
--    (spring.jpa.hibernate.ddl-auto=update) et DataInitializer insere le jeu de donnees
--    de demonstration (comptes, categories, produits, une commande livree).
--
-- Pour le livrable L2 : apres le premier demarrage, exporter la base depuis phpMyAdmin
-- (onglet Exporter, methode Personnalisee, structure + donnees) et joindre le fichier .sql.

CREATE DATABASE IF NOT EXISTS marketplace_artisanat
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE marketplace_artisanat;

-- Verification apres le premier demarrage :
-- SHOW TABLES;
-- SELECT id, nom, email, role FROM utilisateur;
-- SELECT id, nom, prix, stock FROM produit;
