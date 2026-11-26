# Atelier 3 - Spring Data JPA

## Choix de l'interface Repository

Pour les neuf entités du modèle AutoLoc, j'ai choisi `JpaRepository` comme interface de base.

- Il regroupe les fonctionnalités du CRUD avec `List`.
- Il apporte aussi les méthodes de tri, de pagination et de contexte JPA (`flush`, `saveAndFlush`, etc.).
- C'est l'interface la plus adaptée à une application Spring Boot avec JPA et Hibernate.

### Exemples retenus

- `IAgenceRepository extends JpaRepository<Agence, Long>`
- `IContratRepository extends JpaRepository<Contrat, Long>`
- `IPaiementRepository extends JpaRepository<Paiement, Long>`

## Pourquoi `JpaRepository` ?

Le projet AutoLoc a besoin de :

- sauvegarder et récupérer des entités,
- lire les listes complètes,
- gérer le contexte JPA,
- préparer les futurs services métier et contrôleurs REST.

`CrudRepository` serait insuffisant si l'on veut une API plus complète avec `List` et `flush`. `JpaRepository` couvre précisément ce besoin et reste conforme à la convention de nommage `I...Repository` demandée.

## Anomalies SonarQube for IDE à surveiller et corrections

1. `@Data` sur une entité JPA
   - Problème courant : `@Data` sur une classe persistée peut générer du code inutile et poser des problèmes sur les entités avec relations.
   - Correction appliquée : utiliser `@Getter` et `@Setter` uniquement, avec `@NoArgsConstructor` lorsque nécessaire.

2. Imports inutilisés
   - Problème courant : import non utilisé dans les classes Java.
   - Correction appliquée : garder uniquement les imports réellement nécessaires dans les entités et les repositories.

3. Conventions de nommage
   - Problème possible : interface de repository non conforme.
   - Correction appliquée : nommer chaque interface avec le préfixe `I` (`IAgenceRepository`, `IContratRepository`, etc.).

4. Code mort / logique non utile
   - Problème possible : méthodes ou classes sans rôle métier.
   - Correction appliquée : ne garder que les repository interfaces nécessaires et rester dans la couche `repository`.

## Point de vigilance

Il faut garder la règle métier suivante : le code métier passe par le `Contrat` pour gérer ses paiements, sans modifier directement l'enfant dans les compositions. Cela évite les incohérences de la cascade et des relations JPA.

## Conclusion

La couche repository est maintenant structurée conformément au cahier de charges de l'atelier 3, avec les neuf interfaces JPA créées dans le package `tn.esprit.autoloc.repository`.
