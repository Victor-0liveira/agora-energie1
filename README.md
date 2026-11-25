# AGORA-ÉNERGIE ⚡

> Simulateur de Communauté Énergétique Locale et Marché Pair-à-Pair (P2P)
> Projet semestriel · *Programmation Orientée Objet en Java* · 2026-2027 · Groupe 13

## Description du projet

**AGORA-ÉNERGIE** est une application orientée objet en Java qui simule et gère une **communauté énergétique locale (CEL)** : des voisins, immeubles ou petites entreprises (« prosommateurs ») qui produisent, stockent, consomment et **échangent entre eux de l'énergie renouvelable** au lieu de dépendre uniquement du réseau public.

L'application modélise :

- les **membres** de la communauté et leurs **équipements** (panneaux solaires, éoliennes, batteries, véhicules électriques V2G, appareils programmables) ;
- le **réseau local** (`ZoneReseau`) avec ses contraintes physiques : capacité du transformateur, pertes en ligne, conditions environnementales, alertes de surcharge ;
- un **marché interne** (`MarcheEnergie`) avec carnet d'ordres, appariement offre/demande, plusieurs stratégies de tarification et des contrats ;
- une **simulation dans le temps** (`GestionnaireCommunaute`) qui calcule des indicateurs : autoconsommation collective, économies par membre, historique des transactions et des alertes.

Le projet est livré en deux temps : d'abord une **interface console (CLI)** pour valider la logique métier, puis une **interface graphique JavaFX (GUI)** disponible en au moins deux langues (français + une autre langue européenne).

**Objectif :** un démonstrateur (PoC / MVP) crédible, qui pourrait servir de base à une future startup.

| | |
|---|---|
| Rendu final | Dimanche 3 janvier 2027, minuit (canal Teams du groupe) |
| Soutenance | Jeudi 7 janvier 2027, 11h30 – 12h00 (20 min + 10 min de questions) |
| Stack | Java · Maven/Gradle · JUnit · JavaFX · SonarQube/Codacy · Git/GitHub |

---

## Équipe — Groupe 13

| Membre |
|---|
| [Miriam Mendes](https://github.com/USERNAME) |
| [Rania Horri](https://github.com/USERNAME) |
| [Luis Oliveira](https://github.com/USERNAME) |
| [Victor Silva](https://github.com/USERNAME) |

---

## Critères d'évaluation

| Critère | Poids | Ce qui est évalué | Done |
|---|:---:|---|:---:|
| Architecture POO (modélisation, héritage, interfaces, patrons de conception) | 25 % | Diagramme de classes, cohérence du modèle, justification des choix | ⬜ |
| Fonctionnalités et règles métier implémentées | 20 % | Conformité au cahier des charges, gestion des cas limites | ⬜ |
| Tests et qualité du code | 15 % | Couverture ≥ 90 %, JUnit / SonarQube / Codacy, respect SOLID / DRY | ⬜ |
| Documentation (Javadoc, rapport) | 10 % | Complétude et qualité de la Javadoc et du rapport écrit | ⬜ |
| Usage responsable de l'IA générative | 10 % | Journal des prompts, section de métacognition, capacité à expliquer le code | ⬜ |
| Méthode de travail et organisation d'équipe | 10 % | Agilité, répartition des rôles, usage de Git/GitHub | ⬜ |
| Présentation orale et démonstration | 10 % | Clarté, respect du temps, réponses individuelles aux questions | ⬜ |

---

## Exigences

### Membres et équipements

| # | Exigence | Done |
|---|---|:---:|
| E1 | Classe abstraite `MembreCommunaute` (ID, localisation, contrat, solde, historique de consommation/production) avec encapsulation et validation des règles métier (ex. refus d'un solde négatif au-delà d'un seuil) | ⬜ |
| E2 | `ProsommateurResidentiel` hérite de `MembreCommunaute` (foyer avec panneaux solaires et/ou batterie) | ⬜ |
| E3 | `ProsommateurProfessionnel` hérite de `MembreCommunaute` (entreprise/copropriété, volumes plus importants, contraintes contractuelles) | ⬜ |
| E4 | Hiérarchie d'équipements d'**au moins 10 classes** (`Equipement` → `SourceProduction` → …) | ⬜ |
| E5 | `PanneauSolaire` : production selon l'ensoleillement et la surface | ⬜ |
| E6 | `Eolienne` : production selon la vitesse du vent | ⬜ |
| E7 | `BatterieDomestique` : capacité, état de charge, cycles, dégradation | ⬜ |
| E8 | `VehiculeElectriqueV2G` : recharge ou injection au réseau local | ⬜ |
| E9 | `ApplianceProgrammable` : décalage de consommation selon le prix | ⬜ |

### Interfaces (ISP)

| # | Exigence | Done |
|---|---|:---:|
| E10 | `Producteur` : `produireEnergie(instant)`, `capaciteProduction()` | ⬜ |
| E11 | `Consommateur` : `consommerEnergie(instant)`, `besoinEnergie()` | ⬜ |
| E12 | `Stockable` : `stocker(quantite)`, `destocker(quantite)`, `niveauStock()` | ⬜ |
| E13 | `Negociable` : `proposerOffre(offre)`, `accepterOffre(offre)`, `retirerOffre(offre)` | ⬜ |
| E14 | `Pilotable` : `activer()`, `desactiver()`, `reprogrammer(instant)` | ⬜ |

### Réseau

| # | Exigence | Done |
|---|---|:---:|
| E15 | `ZoneReseau` : capacité maximale de transit (transformateur local) | ⬜ |
| E16 | Pertes en ligne selon la distance entre membres | ⬜ |
| E17 | Conditions environnementales dynamiques (ensoleillement, vent, température) | ⬜ |
| E18 | Alertes de surcharge : flux dépassant la capacité détectés et refusés/renégociés | ⬜ |
| E19 | `Equipement.produire()/consommer()` interroge la `ZoneReseau` pour les facteurs environnementaux | ⬜ |

### Marché de l'énergie

| # | Exigence | Done |
|---|---|:---:|
| E20 | `MarcheEnergie` : carnet d'ordres (offres de vente / demandes d'achat) et appariement | ⬜ |
| E21 | Tarification via le **patron Stratégie** : prix fixe communautaire, enchère, tarification dynamique | ⬜ |
| E22 | `Transaction` : horodatage, quantité, prix, membres, statut (`PROPOSEE`, `ACCEPTEE`, `EXECUTEE`, `ANNULEE`, `REJETEE_RESEAU`) | ⬜ |
| E23 | `Contrat` : `ContratFixe`, `ContratVariable`, `ContratCommunautaire` avec règles de facturation propres | ⬜ |
| E24 | Exceptions métier dédiées : offre invalide, solde insuffisant, dépassement de capacité réseau, contrat expiré | ⬜ |

### Gestion de la communauté et simulation

| # | Exigence | Done |
|---|---|:---:|
| E25 | `GestionnaireCommunaute` : simulation avec pas de temps configurable (heure ou jour) | ⬜ |
| E26 | Taux d'autoconsommation collective | ⬜ |
| E27 | Économies par membre et pour la communauté | ⬜ |
| E28 | Historique des transactions et des alertes réseau | ⬜ |
| E29 | Suggestion du membre le plus adapté pour absorber un excédent ou combler un déficit | ⬜ |

### Interfaces utilisateur

| # | Exigence | Done |
|---|---|:---:|
| E30 | **CLI** : créer membres et équipements, lancer des pas de simulation, passer des offres, consulter soldes et historiques | ⬜ |
| E31 | **GUI JavaFX** : visualisation de la `ZoneReseau` et des flux, tableau de bord du marché, affichage des alertes | ⬜ |
| E32 | GUI disponible en **au moins 2 langues** (français + une autre) | ⬜ |

### Livrables

| # | Exigence | Done |
|---|---|:---:|
| L1 | Projet Java complet en `.zip`, nommé avec les noms des membres | ⬜ |
| L2 | Rapport : page de garde, cahier des charges, nouvelles fonctionnalités, architecture (diagramme de composants + diagramme de classes), qualité, méthode de travail | ⬜ |
| L3 | Journal des prompts (date, membre, outil, prompt, résumé de la réponse, modifications et justification) | ⬜ |
| L4 | Section de métacognition sur l'usage de l'IA (1–2 pages) | ⬜ |
| L5 | PPTX de présentation + démonstration | ⬜ |

### Bonus (optionnel)

| # | Extension | Done |
|---|---|:---:|
| B1 | `OptimiseurEchange` (patron Stratégie) : appariement optimal (pertes, équité) | ⬜ |
| B2 | Prévision simple de production/consommation | ⬜ |
| B3 | Sérialisation Java de l'état de la simulation | ⬜ |
| B4 | Graphiques JavaFX (prix, autoconsommation, batteries) | ⬜ |
| B5 | Simulation d'incident (panne, cyberattaque) et résilience | ⬜ |

---

## Liste de contrôle (checklist) pour l'implémentation

- [ ] Toutes les classes, méthodes publiques et champs sont documentés avec Javadoc
- [ ] Le projet a été construit de manière évolutive : mode Console (CLI) d'abord, JavaFX (GUI) ensuite
- [ ] Le code respecte la règle DRY, avec une utilisation efficace de l'héritage pour mutualiser les fonctionnalités communes
- [ ] Le projet compte au moins 10 classes en relation d'héritage et 5 interfaces
- [ ] Le code respecte les principes SOLID, en particulier SRP et OCP
- [ ] Les tests unitaires couvrent au moins 90 % des fonctionnalités
- [ ] Le code respecte les conventions de nommage
- [ ] Les exceptions métier sont traitées de manière adéquate et spécifique
- [ ] Les données sont correctement encapsulées (modificateurs d'accès, getters/setters, immutabilité si pertinent)
- [ ] Le projet est portable via un gestionnaire de dépendances (Maven ou Gradle)
