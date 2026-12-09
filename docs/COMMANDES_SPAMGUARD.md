# Guide technique des commandes — SpamGuard

Ce guide décrit les commandes d'installation, d'entraînement, d'exécution, de
test et de déploiement local recensées dans le dépôt SpamGuard. Les exemples
sont écrits pour **PowerShell sous Windows** et doivent être lancés depuis la
racine du dépôt, sauf indication contraire. Les commandes Git de la dernière
section sont des commandes de collaboration, pas des prérequis à l'exécution
de l'application.

## 1. Prérequis et repères

- Python **3.13** est requis. `pyproject.toml` fixe la plage `>=3.13,<3.14`.
- Le SDK Android et un téléphone ou émulateur sont nécessaires pour installer
  l'application Android.
- Le module Android requiert un JDK 17, avec `compileSdk` et `targetSdk` 35.
- La première exécution de Gradle peut télécharger sa distribution et les
  dépendances Android; une connexion Internet peut alors être nécessaire.
- Le serveur API local sert au développement et aux tests Python. L'application
  Android utilise par défaut l'API HTTPS hébergée et ne nécessite pas de serveur
  local pour analyser un message.

Dans PowerShell, se placer à la racine du dépôt `SpamGuard`. Les chemins
Windows commençant par `.\` sont relatifs à ce dossier.

## 2. Créer l'environnement Python

```powershell
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
python --version
python -m pip install -r requirements.txt
```

1. `py -3.13 -m venv .venv` demande au lanceur Windows `py` de créer un
   environnement virtuel nommé `.venv` avec Python 3.13. Cela isole les
   paquets du projet des autres installations Python.
2. `.\.venv\Scripts\Activate.ps1` active cet environnement pour le terminal
   PowerShell courant. Le préfixe `(.venv)` apparaît généralement dans
   l'invite. Une nouvelle fenêtre PowerShell doit réactiver l'environnement.
3. `python --version` vérifie l'interpréteur qui sera utilisé. Le résultat doit
   indiquer Python 3.13.x.
4. `python -m pip install -r requirements.txt` installe les dépendances
   applicatives listées dans le fichier : pandas, scikit-learn, joblib,
   FastAPI et Uvicorn (avec ses extras `standard`). `python -m pip` garantit
   que pip appartient à l'interpréteur Python actif.

Pour ajouter les outils de test et leurs dépendances :

```powershell
python -m pip install -r requirements-dev.txt
```

`requirements-dev.txt` inclut `requirements.txt` ainsi que `httpx`, utilisé
par le client de test FastAPI.

Si l'activation PowerShell est bloquée par la stratégie d'exécution de
l'ordinateur, ouvrir un terminal autorisé ou ajuster cette stratégie selon
les règles de votre organisation; ne pas exécuter un script téléchargé
inconnu. Ne pas continuer avec un autre Python : le projet cible la version
3.13.

## 3. Entraîner et évaluer le modèle

```powershell
python ml/train.py
```

À lancer depuis la racine, après installation des dépendances et vérification
de la présence de `ml/data/SMSSpamCollection`.

Le script :

- lit le corpus tabulé et vérifie que les libellés sont `ham` ou `spam` et
  qu'aucun message n'est vide;
- sépare les données en apprentissage et test avec une séparation stratifiée
  de 80/20 et `random_state=42`;
- entraîne les deux pipelines TF-IDF : Naive Bayes multinomial et régression
  logistique;
- affiche les rapports de classification et matrices de confusion;
- sélectionne le modèle au meilleur F1 de la classe `spam`, puis affiche les
  métriques et quelques prédictions d'exemple.

Les fichiers produits sont `ml/modele/spam_model.joblib` (pipeline complet
sérialisé) et `ml/modele/metrics.json` (algorithme retenu, exactitude,
précision, rappel, F1, tailles des jeux et date). Ces deux fichiers sont
nécessaires au démarrage de l'API. Réentraîner le modèle les remplace.

**Important :** le corpus SMS est en anglais. Le résultat est une
classification automatique, pas une preuve qu'un message est frauduleux.

## 4. Démarrer l'API FastAPI

Le modèle doit avoir été entraîné au moins une fois. Lancer l'API en local
uniquement sur l'ordinateur :

```powershell
python -m uvicorn api.main:app --reload --host 127.0.0.1 --port 8000
```

Dans `api.main:app`, `api.main` désigne le module Python `api/main.py` et
`app` l'objet FastAPI qui s'y trouve.

- `python -m uvicorn` démarre Uvicorn depuis l'environnement Python actif.
- `--reload` redémarre le serveur lorsque des fichiers Python changent;
  option de développement, non destinée à la production.
- `--host 127.0.0.1` limite l'écoute à l'ordinateur local.
- `--port 8000` utilise le port 8000.

Pour permettre au téléphone d'atteindre l'API par le réseau Wi-Fi local,
lancer plutôt :

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

`0.0.0.0` écoute sur les interfaces réseau de l'ordinateur; ce n'est pas
l'adresse à saisir dans l'application. À utiliser seulement sur un réseau de
confiance et pour le développement. Le manifeste Android autorise HTTP en
clair pour le serveur local : ne pas considérer cette configuration comme
adaptée à un déploiement public.

Garder ce terminal ouvert pendant l'utilisation. `Ctrl+C` arrête Uvicorn.
Ouvrir <http://localhost:8000/docs> dans un navigateur pour la documentation
interactive OpenAPI/Swagger. `/redoc` fournit l'autre vue générée par FastAPI.

### Routes HTTP fournies par l'API

| Méthode et route | Utilité | Réponse attendue |
|---|---|---|
| `GET /api/sante` | Vérifier que l'API répond. | HTTP 200, `{"statut":"ok"}` |
| `GET /api/modele` | Lire les métriques du dernier entraînement. | HTTP 200 et les champs stockés dans `metrics.json`. |
| `POST /api/analyser` | Classer un texte. | HTTP 200 avec `spam`, `label` et `probabilite_spam`. |

Pour tester avec Swagger, ouvrir `/docs`, choisir une route, cliquer sur
**Try it out**, saisir le corps JSON pour `POST /api/analyser`, puis cliquer
sur **Execute**. Exemple de corps :

```json
{"texte":"Congratulations! You won a free iPhone. Click here to claim"}
```

Le champ `texte` doit contenir de 1 à 1 000 caractères après suppression des
espaces extérieurs. Une valeur absente, vide ou trop longue retourne HTTP 422
et un message de validation. Le seuil de décision du code est
`probabilite_spam >= 0.5`.

## 5. Exécuter les tests automatisés

Après l'installation des dépendances de test **et** la génération du modèle :

```powershell
python -m unittest discover -s tests -v
```

- `unittest` lance le framework de test standard de Python.
- `discover -s tests` recherche les tests dans le dossier `tests`.
- `-v` affiche le nom et le résultat de chaque test.

Les tests présents vérifient la route de santé, la forme des métriques, la
classification d'exemples spam/ham et le rejet des textes invalides (HTTP
422). L'import de `api.main` charge le modèle; si `spam_model.joblib` ou
`metrics.json` manque, exécuter d'abord `python ml/train.py`.

## 6. Utiliser l'API hébergée depuis Android

L'URL par défaut de l'application est
`https://spamguard.sikapal.org/`. Le téléphone peut être connecté en Wi-Fi ou
en 4G; ni serveur API sur le PC ni `adb reverse` ne sont nécessaires.

Dans le menu ⚙️, le préréglage **Serveur hébergé** rétablit cette URL. Après
une mise à jour, les préférences Android peuvent encore contenir une ancienne
adresse locale; sélectionnez le préréglage ou désinstallez l'ancienne version
pour repartir sur la configuration par défaut.

L'écran vérifie l'API à chaque retour au premier plan et lorsqu'on touche la
pastille d'état. Les causes des pannes réseau sont affichées et inscrites dans
Logcat; un code HTTP 404 ou 422 est une réponse du serveur, distincte d'une
panne de connexion. Les résultats d'API et le tableau des erreurs sont dans
`REPONSES.md`.

L'application n'autorise pas HTTP en clair. Le fichier
`android/app/src/main/AndroidManifest.xml` conserve
`<uses-permission android:name="android.permission.INTERNET" />`; la déclaration
`usesCleartextTraffic` et le fichier de configuration réseau, utilisés pour
le serveur local HTTP, ne sont plus présents.

Pour vérifier l'API indépendamment de l'application, ouvrir
<https://spamguard.sikapal.org/api/sante> sur le téléphone ou le PC. La réponse
attendue est `{"statut":"ok"}`. La documentation interactive est disponible
sur <https://spamguard.sikapal.org/docs>.

## 7. Construire et installer l'application Android

Depuis la racine du dépôt :

```powershell
.\android\gradlew.bat -p android :app:installDebug
```

- `.\android\gradlew.bat` lance le Gradle Wrapper du projet; il utilise la
  version définie dans `android/gradle/wrapper/gradle-wrapper.properties`.
- `-p android` indique que le projet Gradle se trouve dans `android`.
- `:app:installDebug` assemble la variante de débogage puis l'installe sur
  l'appareil Android connecté ou l'émulateur choisi.

Pour construire l'APK sans l'installer :

```powershell
.\android\gradlew.bat -p android :app:assembleDebug
```

L'APK générée se trouve dans
`android/app/build/outputs/apk/debug/app-debug.apk`. `installDebug` nécessite
un appareil détecté/autorisé ou un émulateur en fonctionnement. Il ne lance
pas nécessairement l'écran de l'application : l'ouvrir sur l'appareil après
l'installation.

## 8. Commandes de collaboration Git

Les commandes ci-dessous figurent dans les consignes de travail du projet.
Elles supposent que le dépôt distant s'appelle `origin` et que la branche
d'intégration est `develop`.

```powershell
git fetch origin
git switch develop
git pull origin develop
git switch -c feature/nom-fonctionnalite
# Modifier les fichiers, puis lancer les tests pertinents.
git add .
git commit -m "feat: description claire"
git push -u origin feature/nom-fonctionnalite
```

- `git fetch origin` actualise les références distantes sans modifier les
  fichiers de travail.
- `git switch develop` bascule sur la branche locale `develop`.
- `git pull origin develop` récupère et intègre la branche distante
  `origin/develop`.
- `git switch -c ...` crée une branche de fonctionnalité et y bascule.
- `git add .` prépare toutes les modifications du dossier courant. Vérifier
  `git status` avant cette commande; pour éviter d'inclure des fichiers
  étrangers à la tâche, préférer `git add chemin/du/fichier`.
- `git commit -m ...` crée un commit à partir des changements préparés.
- `git push -u ...` publie la branche et configure sa branche amont.

Adapter le nom de branche et le message du commit. Ne pas lancer le workflow
sur `develop` si les règles de contribution du groupe demandent une branche
de fonctionnalité.

## 9. Ordre de démarrage rapide

Pour installer les dépendances, entraîner le modèle, démarrer l'API et lancer
les tests, exécuter depuis la racine dans un terminal PowerShell :

```powershell
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
python --version
python -m pip install -r requirements-dev.txt
python ml/train.py
python -m unittest discover -s tests -v
python -m uvicorn api.main:app --reload --host 127.0.0.1 --port 8000
```

Si les tests Python ont besoin d'un serveur local, Uvicorn reste au premier
plan dans son terminal; l'API Android utilise indépendamment le serveur HTTPS
hébergé.
