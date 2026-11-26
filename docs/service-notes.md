# Atelier 4 — IoC, injection et couche Service

## A. Modes d'injection comparés

| Critère | Constructeur (retenu) | Attribut (`@Autowired`) |
|---|---|---|
| Champ `final` | Oui | Non |
| Dépendance visible dans la construction | Oui, dans le constructeur généré par `@RequiredArgsConstructor` | Non, elle est cachée dans le corps de la classe |
| Utilisation hors du conteneur Spring | Possible si le repository est fourni | L'attribut reste nul |
| Qualité | Dépendance obligatoire et objet valide dès sa création | État incomplet possible ; SonarQube for IDE signale notamment S6813 |

## B. Services

Tous les services sont des beans `@Service` singleton sans état, et reçoivent leurs repositories par constructeur grâce à `@RequiredArgsConstructor`. Les repositories sont des interfaces Spring Data JPA.

| Service | Dépendance injectée | Mode | Justification |
|---|---|---|---|
| `AgenceServiceImpl` | `IAgenceRepository` | Constructeur | CRUD et vérification du nom obligatoire |
| `EmployeServiceImpl` | `IEmployeRepository` | Constructeur | CRUD et vérification du nom obligatoire |
| `VehiculeServiceImpl` | `IVehiculeRepository` | Constructeur | CRUD et refus d'un tarif journalier négatif |
| `EquipementServiceImpl` | `IEquipementRepository` | Constructeur | CRUD et vérification du libellé obligatoire |
| `ClientServiceImpl` | `IClientRepository` | Constructeur | CRUD et vérification du nom et de l'e-mail |
| `ReservationServiceImpl` | `IReservationRepository` | Constructeur | CRUD et contrôle de l'ordre des dates |
| `ContratServiceImpl` | `IContratRepository` | Constructeur | CRUD, montant non négatif et paiements gérés par cascade |
| `PaiementServiceImpl` | `IPaiementRepository` | Constructeur | Consultation uniquement ; les écritures passent par le contrat |
| `MaintenanceServiceImpl` | `IMaintenanceRepository` | Constructeur | CRUD et contrôle de l'ordre des dates |

Le modèle actuel ne comporte ni quantité pour `Equipement`, ni montant/coût pour `Maintenance` : aucune règle sur ces champs absents ne peut donc être appliquée. Les associations reçues sont persistées telles quelles. Les identifiants sont `idAgence`, `idClient`, `idContrat`, `idEmploye`, `idEquipement`, `idMaintenance`, `idPaiement`, `idReservation` et `idVehicule`.

## C. Diagnostic des erreurs du conteneur

1. **`IContratService` introuvable** : `ContratServiceImpl` peut ne pas être annoté `@Service`, ou être placé hors de `tn.esprit.autoloc` et de son scan de composants. Ajouter le stéréotype et conserver l'implémentation dans le sous-package `service`.
2. **Deux beans `INotificateur`** : annoter une implémentation avec `@Primary` pour en faire le choix par défaut, ou annoter le paramètre du constructeur avec `@Qualifier("emailNotificateur")` pour désigner explicitement le bean souhaité.
3. **Cycle service client/réservation** : les deux constructeurs exigent que l'autre bean soit déjà créé, ce qui empêche Spring de terminer leur instanciation. Extraire la responsabilité commune dans un service séparé ou faire dépendre les deux services d'une couche inférieure commune.

## D. Anomalies SonarQube for IDE et corrections

| Règle / anomalie | Explication | Correction |
|---|---|---|
| S6813 — injection par attribut | Dépendance cachée, champ non final, service incomplet hors conteneur | Injection par constructeur avec un champ `final` et `@RequiredArgsConstructor` |
| S112 — exception générique | `RuntimeException` ne décrit pas l'absence de ressource | `ResourceNotFoundException` dédiée pour les ressources absentes |
| `@Data` sur une entité JPA | `equals`, `hashCode` et `toString` générés peuvent parcourir des associations et perturber JPA | Conserver des annotations Lombok ciblées (`@Getter`, `@Setter`, `@NoArgsConstructor`) |
| Imports inutilisés | Réduisent la lisibilité et sont signalés par l'analyse statique | Supprimer les imports inutilisés |

## E. Compréhension

1. Spring détecte la classe `ContratServiceImpl` grâce au scan de composants, crée son bean, et appelle le constructeur généré par Lombok en lui fournissant le proxy `IContratRepository`. Le code applicatif n'écrit pas `new ContratServiceImpl(...)`.
2. Le contrôleur dépend de `IContratService` pour rester lié à une abstraction et ne pas dépendre de l'implémentation. Il passe par le service afin que les règles métier ne soient pas contournées par un accès direct au repository.
3. Un singleton est partagé par les requêtes simultanées : conserver dans un champ un « contrat courant » permettrait à deux requêtes d'écraser l'état l'une de l'autre et de répondre avec le mauvais contrat.
4. `update` charge l'entité persistée puis ne copie que ses champs modifiables. Cela protège l'identifiant et les associations/collections non présentes dans le corps de la requête ; les paiements du contrat sont conservés.
5. `@Component` marque une classe détectable par le scan ; `@Bean` déclare explicitement un objet retourné par une méthode de configuration. `@Primary` désigne le candidat par défaut sur une classe ; `@Qualifier` choisit explicitement un bean au point d'injection. Le paiement fait partie de la composition `Contrat` et est persisté/supprimé par cascade ; l'API ne permet donc pas de créer, modifier ou supprimer un paiement indépendamment de son contrat.
