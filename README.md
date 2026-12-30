# StockFlow

API REST de gestion de stock construite avec Java 21, Spring Boot 4.0.11, Maven et PostgreSQL.

## Prérequis

- JDK 21
- Maven 3.6.3 ou supérieur
- PostgreSQL 14 ou supérieur

## Configuration locale

Créez une base et un utilisateur PostgreSQL. Par exemple, depuis `psql` :

```sql
CREATE USER stockflow WITH PASSWORD 'changez-moi';
CREATE DATABASE stockflow OWNER stockflow;
```

Configurez les variables avant de lancer l’application. Les valeurs suivantes utilisent PowerShell :

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/stockflow"
$env:DB_USERNAME = "stockflow"
$env:DB_PASSWORD = "votre-mot-de-passe"
```

Les noms acceptés sont `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`, `DDL_AUTO` et `FLYWAY_BASELINE_ON_MIGRATE`.

## Migrations de base de données

Flyway crée et fait évoluer le schéma au démarrage de l’application, à partir des scripts de `src/main/resources/db/migration`. Hibernate vérifie seulement que les entités correspondent au schéma (`DDL_AUTO=validate`) et ne le modifie plus.

Pour changer le schéma, ajoutez un nouveau fichier, par exemple `V2__add_product_category.sql`, avec la modification de l’entité correspondante. Ne modifiez jamais un script déjà appliqué : Flyway contrôle son empreinte et refuserait de démarrer.

Une base créée par Hibernate avant l’arrivée de Flyway contient déjà le schéma V1. Lancez l’application une fois avec `FLYWAY_BASELINE_ON_MIGRATE=true` pour l’enregistrer en version 1 sans perdre de données. Docker Compose active déjà cette option pour le développement local; elle reste désactivée par défaut ailleurs.

Le test `DatabaseMigrationTest` applique les migrations à un PostgreSQL temporaire (Testcontainers) et échoue si les entités et le schéma divergent. Il est ignoré si Docker n’est pas disponible.

## Lancement

Depuis la racine du projet :

```bash
mvn spring-boot:run
```

Pour construire le JAR et exécuter les tests :

```bash
mvn clean verify
java -jar target/stockflow-0.0.1-SNAPSHOT.jar
```

L’API écoute par défaut sur `http://localhost:8080`.

## Lancement avec Docker Compose

Docker et le plugin Docker Compose doivent être installés. Copiez le fichier d’exemple, puis remplacez le mot de passe par une valeur locale :

```powershell
Copy-Item .env.example .env
```

```bash
docker compose up --build -d
docker compose ps
```

Compose démarre PostgreSQL, attend que sa vérification de santé réussisse, puis lance l’API sur le port hôte `8081` (modifiable avec `APP_PORT` dans `.env`) et l’interface web sur `http://localhost:3000` (modifiable avec `FRONTEND_PORT`). Ouvrez `http://localhost:8081` pour être redirigé vers Swagger, ou consultez `http://localhost:8081/actuator/health`. Le lancement direct avec Maven écoute toujours par défaut sur `8080`.

Pour arrêter l’application tout en conservant les données :

```bash
docker compose down
```

Pour supprimer aussi les données PostgreSQL locales :

```bash
docker compose down -v
```

Le conteneur applicatif utilise un utilisateur non privilégié. Les identifiants PostgreSQL viennent du fichier `.env`, qui est exclu de Git.

## Intégration continue

Le workflow GitHub Actions `.github/workflows/ci.yml` se lance sur chaque push vers `main` et sur les pull requests ciblant `main`. Il installe Java 21, exécute `mvn clean verify`, conserve les rapports JUnit et JaCoCo comme artefact pendant 14 jours, puis analyse les sources et l’image Docker avec Trivy. Une vulnérabilité critique détectée fait échouer le workflow. Après Trivy, SonarCloud analyse les classes et le rapport JaCoCo existants; le job attend le résultat du Quality Gate et échoue s’il est rouge. Les pull requests externes n’exécutent pas SonarCloud, car GitHub ne leur transmet pas `SONAR_TOKEN`. Après réussite de toutes ces étapes, un push vers `main` publie les images de l’API et du frontend dans GHCR avec un tag SHA complet et le tag `latest`. Un autre job vérifie le code Terraform, Ansible et Kubernetes. Un job séparé vérifie les types, construit l’image du frontend et l’analyse avec Trivy; aucune image n’est publiée si l’un des deux jobs échoue. Les pull requests ne publient aucune image. Le rapport de couverture est aussi généré localement dans `target/site/jacoco/index.html`.

## Configuration SonarCloud

Importez le dépôt `yassine-A13/stockflow-devops` dans SonarCloud, sélectionnez l’analyse basée sur CI, puis créez un token autorisé à analyser le projet. Dans les paramètres GitHub du dépôt, ouvrez **Settings > Secrets and variables > Actions** et configurez :

- Le secret `SONAR_TOKEN` avec la valeur du token SonarCloud.
- La variable `SONAR_ORGANIZATION` avec la clé de l’organisation SonarCloud.
- La variable `SONAR_PROJECT_KEY` avec la clé du projet SonarCloud.

Le workflow épingle SonarScanner for Maven à `5.9.0.7382`, utilise le rapport JaCoCo `target/site/jacoco/jacoco.xml` et attend le Quality Gate. Aucun token ne doit être ajouté au POM ou au dépôt.

Pour récupérer l’image publiée :

```bash
docker pull ghcr.io/yassine-a13/stockflow-devops:latest
docker pull ghcr.io/yassine-a13/stockflow-devops:<commit-sha>
docker pull ghcr.io/yassine-a13/stockflow-devops-frontend:latest
```

Remplacez `<commit-sha>` par le SHA complet du commit publié. Si le package GHCR est privé, connectez-vous avec un compte GitHub et un PAT disposant de `read:packages` avant le `docker pull` :

```bash
docker login ghcr.io -u <github-username>
```

Docker demande le PAT de manière interactive; ne le stockez pas dans le dépôt. Après la première publication, réglez la visibilité du package depuis ses paramètres GitHub selon le mode de distribution souhaité.

## Architecture

### Du code à la production

```mermaid
flowchart LR
    repo["Pull request<br/>fusionnée"] --> checks["Tests<br/>SonarCloud<br/>Trivy"]
    checks --> images["Images<br/>dans GHCR"]
    images --> dev[dev]
    dev --> recette[recette]
    recette --> approval["Approbation<br/>manuelle"]
    approval --> prod[prod]
```

GitHub Actions exécute toutes ces étapes et s’arrête à la première qui échoue. Chaque image porte le SHA de son commit. Chaque déploiement ouvre une session Azure temporaire par OIDC, sans mot de passe enregistré dans GitHub, avec des droits limités à son environnement.

### Sur Azure

```mermaid
flowchart TB
    user([Utilisateur]) -->|HTTPS| traefik

    subgraph aks ["Cluster AKS : 2 machines"]
        traefik["Ingress Traefik<br/>TLS et filtre des adresses IP"]

        subgraph env ["dev, recette, prod"]
            front[Frontend Nginx]
            api["API Spring Boot<br/>copies ajustées par HPA"]
            db[("PostgreSQL<br/>disque persistant")]
            front --> api --> db
        end

        subgraph monitoring [Supervision]
            prometheus[Prometheus]
            alloy[Alloy]
            loki[Loki]
            grafana[Grafana]
            alertmanager[Alertmanager]
            prometheus -->|alertes| alertmanager
            prometheus -->|métriques| grafana
            alloy --> loki -->|logs| grafana
        end

        traefik --> front
        api -->|métriques| prometheus
        env -->|logs| alloy
    end

    alertmanager --> mail([Alerte par e-mail])
    grafana --> admin([Administrateur])
```

Chaque environnement a ses propres copies du frontend, de l’API et de la base, dans un espace de noms isolé. Terraform crée le réseau, le cluster et les identités; son état est stocké et verrouillé dans Azure. Ansible installe ensuite Traefik, le certificat Let’s Encrypt et la supervision. L’API peut monter à 3 copies en prod, et à 2 en dev et en recette.

## Déploiement sur Azure

| Étape | Outil | Dossier |
| --- | --- | --- |
| Créer le réseau, le cluster AKS, les environnements et les identités | Terraform | `infra/terraform/` |
| Installer l’Ingress, HTTPS, la supervision, les logs et la première version de l’application | Ansible | `infra/ansible/` |
| Déployer les versions suivantes | GitHub Actions et Kustomize | `k8s/` |

Les trois environnements partagent un cluster, mais sont isolés : chacun a son espace de noms, sa base PostgreSQL, son mot de passe, ses règles réseau et une identité GitHub limitée à cet espace de noms.

| Environnement | Adresse | Déploiement |
| --- | --- | --- |
| `prod` | `https://<nom>` | Après approbation dans GitHub |
| `recette` | `https://<nom>:8443` | Automatique |
| `dev` | `https://<nom>:9443` | Automatique |

`<nom>` est la valeur `host_name` affichée par Terraform. L’API n’a pas d’authentification : seules les adresses `ALLOWED_IPS` peuvent ouvrir l’application.

### Installation

Depuis [Azure Cloud Shell](https://shell.azure.com) en mode Bash, avec votre adresse IP publique, visible sur `https://ifconfig.me` depuis votre navigateur :

```bash
git clone https://github.com/yassine-A13/stockflow-devops.git
cd stockflow-devops
ALLOWED_IPS=<votre-ip>/32 ./infra/terraform/stack.sh up
```

Terraform affiche les changements et demande une confirmation; ajoutez `-auto-approve` pour l’éviter. Son état est stocké et verrouillé dans un compte de stockage Azure. Les mots de passe des bases n’y figurent pas, mais il contient les accès administrateur du cluster : ne partagez pas ce compte de stockage.

Dans GitHub, créez les environnements `dev`, `recette` et `prod`, avec pour chacun la variable `AZURE_CLIENT_ID` affichée par Terraform. Ajoutez une approbation obligatoire à `prod`. Les variables communes du dépôt sont `AZURE_TENANT_ID`, `AZURE_SUBSCRIPTION_ID`, `AKS_RESOURCE_GROUP` (`stockflow-platform-rg`) et `AKS_CLUSTER` (`stockflow`).

Pour changer seulement les adresses autorisées ou la configuration du cluster, relancez Ansible :

```bash
ALLOWED_IPS=<ip-1>/32,<ip-2>/32 ./infra/ansible/configure.sh
```

### Détruire et recréer

```bash
ALLOWED_IPS=<votre-ip>/32 ./infra/terraform/stack.sh recreate -auto-approve
```

Les bases de données sont supprimées. L’adresse publique et les identités GitHub sont conservées. L’application est redéployée dans les trois environnements avec la version du commit local, qui doit déjà être publiée; pour en choisir une autre, indiquez son SHA complet dans `APP_VERSION`. Là où l’application est déjà installée, seul le pipeline change sa version.

### Revenir à une version précédente

Dans GitHub, ouvrez **Actions > Deploy > Run workflow**, puis choisissez l’environnement et le SHA complet d’un commit déjà publié. Les migrations de base de données ne sont pas annulées.

### Sauvegarder une base

Il n’y a pas de sauvegarde automatique :

```bash
kubectl exec database-0 --namespace stockflow-prod -- pg_dump -U stockflow stockflow > stockflow.sql
```

### Supervision, logs et alertes

Prometheus collecte les métriques des trois environnements et les conserve 15 jours. Loki conserve les logs 7 jours. Grafana affiche les deux dans un tableau de bord en lecture seule, sans adresse publique :

```bash
az aks get-credentials --admin --resource-group stockflow-platform-rg --name stockflow
kubectl port-forward service/grafana 3001:3000 --namespace monitoring
```

Puis ouvrez `http://localhost:3001`.

| Alerte | Condition |
| --- | --- |
| `ApiDown` | Aucune copie de l’API ne répond pendant 1 minute |
| `HighErrorRate` | Plus de 5 % d’erreurs serveur |
| `SlowResponses` | 5 % des requêtes dépassent 300 ms |

Pour recevoir les alertes par e-mail, lancez `configure.sh` avec `ALERT_EMAIL` et `ALERT_SMTP_PASSWORD`. Avec Gmail, créez un mot de passe d’application. Ces valeurs sont conservées uniquement dans un secret Kubernetes.

### Économiser le crédit étudiant

```bash
az aks stop --resource-group stockflow-platform-rg --name stockflow
```

Redémarrez avec `az aks start` et les mêmes options. L’équilibreur de charge, l’adresse et les disques restent facturés.

## API

| Méthode | URL | Description |
| --- | --- | --- |
| GET | `/api/products` | Lister les produits |
| GET | `/api/products/{id}` | Consulter un produit |
| POST | `/api/products` | Créer un produit |
| PUT | `/api/products/{id}` | Modifier les informations d’un produit (hors quantité) |
| DELETE | `/api/products/{id}` | Supprimer un produit sans mouvement associé |
| GET | `/api/products/search?name=clavier` | Rechercher par nom |
| GET | `/api/products/low-stock` | Produits dont la quantité est inférieure ou égale au seuil |
| POST | `/api/stock-movements/entry` | Enregistrer une entrée |
| POST | `/api/stock-movements/exit` | Enregistrer une sortie |
| GET | `/api/stock-movements` | Historique complet |
| GET | `/api/stock-movements/product/{productId}` | Historique d’un produit |

Exemple de création d’un produit :

```json
{
  "name": "Clavier mécanique",
  "description": "Clavier USB",
  "reference": "CLAV-001",
  "purchasePrice": 450.00,
  "sellingPrice": 650.00,
  "quantity": 10,
  "minimumStock": 3
}
```

Exemple de mouvement :

```json
{
  "productId": 1,
  "quantity": 4,
  "description": "Réception fournisseur"
}
```

Une sortie supérieure au stock disponible renvoie `409 Conflict`. La documentation interactive OpenAPI est à `/swagger-ui.html`, le JSON OpenAPI à `/v3/api-docs` et l’état Actuator à `/actuator/health`.

Lors de la création, `quantity` définit le stock initial. Pour modifier un produit, le corps `PUT` contient les mêmes champs sauf `quantity` : les ajustements suivants passent par les mouvements.

## Organisation

- `entity` : modèle JPA et types de mouvement
- `repository` : accès aux données Spring Data
- `service` : règles métier et transactions
- `controller` : endpoints REST
- `dto` : validation et contrats d’API
- `exception` : erreurs centralisées au format Problem Details
- `config` : emplacement prévu pour la configuration Spring

## Interface web React

Le frontend TypeScript/Vite se trouve dans `frontend/`. Il consomme les endpoints REST ci-dessus, sans données de démonstration. Démarrez d’abord l’API et PostgreSQL (par exemple avec `docker compose up --build -d` à la racine), puis dans un autre terminal :

```powershell
cd frontend
npm install
npm run dev
```

Ouvrez l’adresse affichée par Vite (par défaut `http://localhost:5173`). Le proxy Vite redirige `/api` vers `http://localhost:8081`, le port exposé par Docker Compose. Pour une API lancée avec Maven sur le port 8080, définissez avant le démarrage de Vite :

```powershell
$env:VITE_API_PROXY_TARGET = "http://localhost:8080"
npm run dev
```

Pour compiler le frontend : `npm run build` depuis `frontend/`. Le proxy Vite sert uniquement en développement. L’image Docker du frontend (`frontend/Dockerfile`) sert les fichiers compilés avec Nginx, sans privilèges root, et achemine `/api` vers l’adresse définie par `API_UPSTREAM` (`app:8080` par défaut).

Les entrées et sorties verrouillent la ligne produit dans la transaction pour éviter les mises à jour concurrentes perdues. L’historique est conservé avec chaque mouvement.
