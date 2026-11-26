# Atelier 5 — API REST Spring MVC et SpringDoc

## A. Endpoints

Toutes les routes sont préfixées par `/api` grâce à `server.servlet.context-path`. Les opérations de lecture et les suppressions inexistantes renvoient respectivement `404` ; les entrées invalides renvoient `400`.

| Contrôleur | Verbe et route | Service appelé | Succès | Erreurs |
|---|---|---|---|---|
| Contrat | `GET /api/contrats` | `IContratService.findAll` | 200 | — |
| Contrat | `GET /api/contrats/{id}` | `IContratService.findById` | 200 | 404 |
| Contrat | `POST /api/contrats` | `IContratService.create` | 201 | 400 |
| Contrat | `PUT /api/contrats/{id}` | `IContratService.update` | 200 | 400, 404 |
| Contrat | `DELETE /api/contrats/{id}` | `IContratService.deleteById` | 204 | 404 |
| Paiement | `GET /api/paiements` | `IPaiementService.findAll` | 200 | — |
| Paiement | `GET /api/paiements/{id}` | `IPaiementService.findById` | 200 | 404 |
| Agence | `GET /api/agences`, `GET /api/agences/{id}` | `IAgenceService.findAll`, `findById` | 200 | 404 (par id) |
| Agence | `POST /api/agences`, `PUT /api/agences/{id}` | `IAgenceService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Agence | `DELETE /api/agences/{id}` | `IAgenceService.deleteById` | 204 | 404 |
| Employé | `GET /api/employes`, `GET /api/employes/{id}` | `IEmployeService.findAll`, `findById` | 200 | 404 (par id) |
| Employé | `POST /api/employes`, `PUT /api/employes/{id}` | `IEmployeService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Employé | `DELETE /api/employes/{id}` | `IEmployeService.deleteById` | 204 | 404 |
| Véhicule | `GET /api/vehicules`, `GET /api/vehicules/{id}` | `IVehiculeService.findAll`, `findById` | 200 | 404 (par id) |
| Véhicule | `POST /api/vehicules`, `PUT /api/vehicules/{id}` | `IVehiculeService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Véhicule | `DELETE /api/vehicules/{id}` | `IVehiculeService.deleteById` | 204 | 404 |
| Équipement | `GET /api/equipements`, `GET /api/equipements/{id}` | `IEquipementService.findAll`, `findById` | 200 | 404 (par id) |
| Équipement | `POST /api/equipements`, `PUT /api/equipements/{id}` | `IEquipementService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Équipement | `DELETE /api/equipements/{id}` | `IEquipementService.deleteById` | 204 | 404 |
| Client | `GET /api/clients`, `GET /api/clients/{id}` | `IClientService.findAll`, `findById` | 200 | 404 (par id) |
| Client | `POST /api/clients`, `PUT /api/clients/{id}` | `IClientService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Client | `DELETE /api/clients/{id}` | `IClientService.deleteById` | 204 | 404 |
| Réservation | `GET /api/reservations`, `GET /api/reservations/{id}` | `IReservationService.findAll`, `findById` | 200 | 404 (par id) |
| Réservation | `POST /api/reservations`, `PUT /api/reservations/{id}` | `IReservationService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Réservation | `DELETE /api/reservations/{id}` | `IReservationService.deleteById` | 204 | 404 |
| Maintenance | `GET /api/maintenances`, `GET /api/maintenances/{id}` | `IMaintenanceService.findAll`, `findById` | 200 | 404 (par id) |
| Maintenance | `POST /api/maintenances`, `PUT /api/maintenances/{id}` | `IMaintenanceService.create`, `update` | 201, 200 | 400, 404 (PUT) |
| Maintenance | `DELETE /api/maintenances/{id}` | `IMaintenanceService.deleteById` | 204 | 404 |

Un `POST /api/paiements` n'est pas déclaré : Spring MVC répond `405 Method Not Allowed`.

## B. Sérialisation JSON des associations

| Association | Annotation | Justification |
|---|---|---|
| `Contrat.paiements` / `Paiement.contrat` | `@JsonManagedReference("contrat-paiements")` / `@JsonBackReference("contrat-paiements")` | Le JSON du contrat inclut les paiements, sans sérialiser le lien retour. Jackson peut aussi rattacher les paiements au contrat parent lors de la désérialisation. |
| Collections inverses d'agence, client, véhicule et équipement ; `Reservation.contrat` | `@JsonIgnore` | Ce sont des liens inverses non nécessaires aux réponses de ces endpoints ; les ignorer évite les cycles de sérialisation. Le lien propriétaire `Reservation.client` reste désérialisable. |

`@JsonBackReference` désigne spécifiquement le côté retour d'une paire parent/enfant et permet le rattachement au parent lors de la lecture JSON. `@JsonIgnore` exclut simplement une propriété de la sérialisation/désérialisation. Les associations sont exposées directement ici à titre pédagogique ; des DTO éviteraient de coupler l'API aux entités.

## C. Postman et Swagger

Postman envoie et rejoue les requêtes et permet d'asserter les statuts attendus (par exemple `404` pour un identifiant inconnu). Swagger UI affiche le contrat OpenAPI généré depuis les contrôleurs et permet d'exécuter un appel documenté. Ils sont complémentaires. La collection importable se trouve dans [`postman/collections/AutoLoc.postman_collection.json`](../postman/collections/AutoLoc.postman_collection.json) et son environnement dans [`postman/environments/Local.postman_environment.json`](../postman/environments/Local.postman_environment.json).

## D. SonarQube for IDE et qualité

| Anomalie | Explication | Correction |
|---|---|---|
| Injection de dépendance par attribut (S6813) | Dépendance cachée et objet incomplet hors du conteneur | Contrôleurs avec champ de service `final` et `@RequiredArgsConstructor` |
| Entités exposées directement | L'API est couplée au schéma JPA et ses associations peuvent divulguer ou boucler | Annotations Jackson ciblées contre les cycles ; documenter le remplacement futur par des DTO |
| Imports inutilisés | Ajoutent du bruit et échouent aux règles de propreté statique | Supprimer les imports non utilisés |

## E. Compréhension

1. Le `DispatcherServlet` reçoit les requêtes et consulte les mappings Spring MVC déclarés par les annotations pour appeler la méthode correspondante du contrôleur.
2. `ContratController` appelle `IContratService`, qui porte les règles métier, et non le repository directement. L'interface isole le contrôleur de la classe d'implémentation.
3. `POST` renvoie `201 Created` pour indiquer une nouvelle ressource ; `DELETE` renvoie `204 No Content` lorsqu'elle a été supprimée sans représentation à retourner. Une ressource absente est une erreur métier `ResourceNotFoundException`, traduite en `404`, pas une panne serveur `500`.
4. Un paiement appartient à la composition du contrat et est géré par cascade : seul le contrat effectue ses écritures. Un POST sur les paiements reçoit `405 Method Not Allowed`.
5. L'exposition directe d'entités lie l'API à la base, révèle leurs champs et peut sérialiser des proxys ou des associations en cycle. `Contrat.paiements` est une composition à inclure dans le contrat créé ; `Agence.vehicules` est un lien inverse non nécessaire à la représentation de l'agence et est ignoré pour prévenir les cycles.

## Vérification manuelle

Vérifier le démarrage avec MySQL actif, puis tester `GET /api/contrats`, `GET /api/contrats/9999`, la création/modification/suppression d'un contrat et sa cascade vers les paiements. Explorer ensuite `/api/v3/api-docs` et `/api/swagger-ui.html`. Les appels nécessitant des clés étrangères doivent référencer des agences, clients, véhicules et réservations déjà présents.
