# logEtd — Mobile Android

Client mobile **Kotlin + Jetpack Compose** de la plateforme logEtd (immobilier locatif pour étudiants à Monastir). Il cible le backend Spring Boot situé dans `backendWeb/logEtd` du dépôt web principal (`https://github.com/YoussefSlimi/projet-logEtd-`).

Le produit est décliné en trois surfaces : **web** (`frontendWeb/`), **mobile** (ce dépôt) et **backend** (`backendWeb/logEtd`). Ce README couvre le mobile ; les contrats partagés sont dans le dépôt web principal sous `docs/` et `backendWeb/logEtd/docs/05-api/API_ENDPOINTS.md`.

## Stack

- Kotlin + Jetpack Compose (Material 3, icons extended)
- Kotlin Serialization + Retrofit + OkHttp (interceptor logging)
- Room (local cache), DataStore Preferences (sessions/registres locaux)
- Coil (chargement des photos backend)
- Min SDK **26**, Target/Compile SDK **37**, Java 11, Compose (Kotlin plugin)

## Backend URL resolution

`app/build.gradle.kts` résout l’URL du backend dans cet ordre :

1. `backend.baseUrl` dans `local.properties` (non versionné)
2. Variable d’environnement `BACKEND_BASE_URL`
3. Défaut émulateur : `http://10.0.2.2:8082/`

Exemple physique : `backend.baseUrl=http://<LAN-IP-PC>:8082/` (le QR code web pointe vers l’origine LAN du PC).

## Fonctionnalités livrées

- **Tenant** : inscription/login, recherche et détails d’annonces, favoris, demandes de réservation, demandes de visite, preuve de visite (code à usage unique), paiements et messages REST.
- **Owner** : espace propriétaire — création d’annonce, photos, place, suivi des états, demandes reçues.
- **Admin** : tableau de bord, file de validation des annonces `PENDING`, refus, consultation.
- **Design** : thème Rimberio (noir marbre `#151616`, or `#D6A64C`, blanc), animations, photo gallery, carte, thèmes sombre/clair.

## Commandes

```bash
./gradlew assembleDebug     # build debug
./gradlew test              # tests unitaires
./gradlew installDebug     # installation sur émulateur/dispositif
```

## Tests

- Unitaires : Room, DataStore, repositories et viewmodels.
- Contrat backend : `BackendContractTest` qui interroge les endpoints réels du backend.

## Dépendances externes du produit

- Backend : `backendWeb/logEtd` — contrat complet dans `docs/05-api/API_ENDPOINTS.md`.
- Web : `frontendWeb/` — consommation web du même backend, APK distribué via `frontendWeb/public/downloads/logetd.apk`.
- Base de données : PostgreSQL (Flyway).
