# SafetyNet Alerts

API Spring Boot destinée aux services de secours. Elle permet de consulter les habitants et la couverture des casernes, et de gérer les personnes, les affectations de caserne et les dossiers médicaux.

## Démarrer

Prérequis : un JDK 17 et le port local 8080 libre. Depuis la racine du projet sous Windows :

```powershell
.\mvnw.cmd spring-boot:run
```

Le fichier `requests.http` contient des requêtes à lancer dans IntelliJ. Pour un premier essai, envoyer `GET http://localhost:8080/firestation?stationNumber=1`.

## Données et logs

Jackson charge le fichier initial fourni avec l'application. À la première modification réussie, l'application crée le fichier de travail `data/data.json`, puis le relit aux prochains démarrages. Les contrôleurs reçoivent les requêtes, les services appliquent les règles métier et les repositories accèdent aux données.

Log4j 2 écrit dans la console et dans `logs/safetynet-alerts.log`. Les réponses réussies sont tracées en `INFO`, les erreurs traitées en `ERROR` et le calcul de couverture de la caserne en `DEBUG`. Les fichiers de travail et les logs sont générés localement.

## Tests

```powershell
.\mvnw.cmd verify
```

- Surefire : résultats des tests dans `target/surefire-reports/`.
- JaCoCo : rapport HTML dans `target/site/jacoco/index.html`. Le build vérifie un seuil global de 80 % des lignes.
- Les tests CRUD vérifient les écritures sur un fichier JSON temporaire.
