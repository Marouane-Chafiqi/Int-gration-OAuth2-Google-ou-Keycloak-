# TP – OAuth2 / OpenID Connect avec Spring Boot (Google ou Keycloak)

Prérequis : Java 17+, Maven. (Docker pour Keycloak, ou Keycloak installé localement.)

---
## Option A : Google

1. https://console.cloud.google.com/ → créer un projet.
2. **APIs & Services → Écran de consentement OAuth** : type *Externe*, ajouter votre email comme *utilisateur de test*.
3. **Identifiants → Créer des identifiants → ID client OAuth** : type *Application Web*.
4. **URI de redirection autorisé** :  `http://localhost:8080/login/oauth2/code/google`
5. Copier Client ID et Client Secret, puis lancer :

**Linux / macOS**
```
export GOOGLE_CLIENT_ID=xxxx.apps.googleusercontent.com
export GOOGLE_CLIENT_SECRET=GOCSPX-xxxx
mvn spring-boot:run
```
**Windows (PowerShell)**
```
$env:GOOGLE_CLIENT_ID="xxxx.apps.googleusercontent.com"
$env:GOOGLE_CLIENT_SECRET="GOCSPX-xxxx"
mvn spring-boot:run
```
(ou écrire directement les valeurs dans `src/main/resources/application.yml`)

Puis ouvrir http://localhost:8080/profile

---
## Option B : Keycloak (local)

Keycloak utilise par défaut le port 8080 : on le lance sur **8180** pour ne pas entrer en conflit avec l’application.

```
docker run -p 8180:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin \
  quay.io/keycloak/keycloak:25.0 start-dev
```

Dans http://localhost:8180 (admin / admin) :
1. **Create realm** : `ens-realm`
2. **Clients → Create client** : Client ID `spring-oauth-client`, protocole OpenID Connect
   - *Client authentication* : **ON**
   - *Valid redirect URIs* : `http://localhost:8080/login/oauth2/code/keycloak`
   - *Valid post logout redirect URIs* : `http://localhost:8080/*`
3. Onglet **Credentials** : copier le *Client secret*.
4. **Users → Create user** (cocher *Email verified*, renseigner prénom/nom/email), puis onglet *Credentials* → définir un mot de passe (désactiver *Temporary*).

Lancer l’application avec le profil `keycloak` :
```
export KEYCLOAK_CLIENT_SECRET=le-secret-copie
mvn spring-boot:run -Dspring-boot.run.profiles=keycloak
```
(PowerShell : `$env:KEYCLOAK_CLIENT_SECRET="..."`)

Keycloak doit être démarré **avant** l’application (Spring lit les métadonnées à l’`issuer-uri` au démarrage).
La page de login affichera alors deux boutons : Google et Keycloak.

---
## Flux à observer
`/profile` → 302 `/login` → clic sur le fournisseur → `/oauth2/authorization/{id}` → page du fournisseur →
`/login/oauth2/code/{id}?code=...` → échange du code contre Access Token + ID Token → `/profile`.
