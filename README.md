#MEMBRES DU GROUPE
AWALOU SADOU ITT3-RC
FOWA NJAMI MICHELLE ROSEE ITT3-IR
# SpamGuard

Détecteur de SMS frauduleux réalisé dans le cadre du TP de développement des
services et applications mobiles. Le modèle TF-IDF est entraîné sur le jeu
SMS Spam Collection, puis exposé par une API FastAPI.

## Structure du dépôt

```text
SpamGuard/
├── ml/
│   ├── data/SMSSpamCollection
│   ├── modele/                 # Généré par train.py
│   └── train.py
├── api/
│   └── main.py
├── android/                    # Projet Android Studio
├── requirements.txt
├── .gitignore
└── README.md
```

## Environnement requis

Le projet utilise **exclusivement Python 3.13**.

Sous Windows, depuis la racine du dépôt :

```powershell
py -3.13 -m venv .venv
.\.venv\Scripts\Activate.ps1
python --version
python -m pip install -r requirements.txt
```

La commande `python --version` doit afficher Python 3.13.x. Pour installer
les dépendances de test, exécuter `python -m pip install -r requirements-dev.txt`.

## Données et entraînement

Le fichier `ml/data/SMSSpamCollection` est le jeu de données public SMS Spam
Collection (5 574 messages anglais étiquetés `ham` ou `spam`). Il est distribué
par UCI sous licence CC BY 4.0 :

> Almeida, T. & Hidalgo, J. (2011). SMS Spam Collection [Dataset]. UCI Machine
> Learning Repository. https://doi.org/10.24432/C5CC84

Réentraîner et évaluer les deux pipelines (TF-IDF + Naive Bayes, TF-IDF +
régression logistique) sur la même séparation stratifiée 80/20 :

```powershell
python ml/train.py
```

Le script affiche les rapports de classification et matrices de confusion des
deux modèles, retient celui dont le F1 `spam` est le plus élevé, puis écrit
`ml/modele/spam_model.joblib` et `ml/modele/metrics.json`. Le jeu de test n'est
pas utilisé pendant l'entraînement.

Résultats enregistrés dans le dépôt après entraînement :

| Classifieur | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 98,74 % | 99,27 % | 91,28 % | 95,10 % |
| Régression logistique | 98,30 % | 93,92 % | 93,29 % | 93,60 % |

### Questions de cours

1. Un classifieur qui répond toujours `ham` atteint environ 86,6 % d'exactitude
   (4 827 messages `ham` sur 5 574), mais ne détecte aucun spam : son rappel
   `spam` et son F1 `spam` sont nuls. L'exactitude seule masque donc l'effet du
   déséquilibre des classes.
2. Pour un filtre anti-arnaque, un faux négatif laisse passer une arnaque. Le
   rappel `spam` est donc prioritaire, tout en surveillant la précision `spam`
   pour éviter de signaler à tort des messages légitimes.

## API

Le modèle doit être entraîné avant le démarrage du serveur. Depuis la racine :

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Documentation interactive : <http://localhost:8000/docs>

| Méthode | URL | Résultat |
|---|---|---|
| GET | `/api/sante` | `{"statut":"ok"}` |
| GET | `/api/modele` | Métriques enregistrées dans `metrics.json` |
| POST | `/api/analyser` | Prédiction pour `{"texte":"..."}` (1 à 1 000 caractères) |

Une entrée absente, vide ou dépassant 1 000 caractères retourne HTTP 422 avec
un message explicite. La réponse d'analyse contient `spam`, `label` et
`probabilite_spam`.

## Partie finale — Questions de compréhension

1. Seule l'URL de base Retrofit change pour passer au serveur hébergé. Les
   méthodes Retrofit gardent les mêmes chemins (`api/analyser`, `api/sante`,
   `api/modele`) et le serveur conserve le même contrat JSON; les modèles
   Java, le ViewModel et l'interface restent donc compatibles.
2. `10.0.2.2` est une adresse spéciale de l'émulateur Android Studio qui
   désigne l'ordinateur hôte. Sur un téléphone réel, elle ne désigne pas le
   PC; il faudrait utiliser l'IP du PC et un accès réseau approprié. Avec
   l'API hébergée en HTTPS, le téléphone se connecte directement au domaine
   public.
3. `onFailure` signifie qu'aucune réponse HTTP exploitable n'a été reçue
   (par exemple erreur DNS, réseau ou TLS). `onResponse` signifie que le
   serveur a répondu : cela inclut les codes HTTP d'erreur comme 404 ou 422,
   qui doivent être traités à partir du code de réponse.
4. Le serveur hébergé utilise HTTPS; le trafic HTTP en clair n'est donc pas
   nécessaire. La permission Android `INTERNET` reste présente dans le
   manifeste, mais la configuration spéciale de sécurité réseau pour le HTTP
   local a été supprimée.

Le tableau des routes et les résultats des erreurs réseau sont consignés dans
[REPONSES.md](REPONSES.md). Les erreurs variables (mode avion et DNS) doivent
être confirmées sur le téléphone utilisé pour les captures.

## Tests

Après l'installation des dépendances de test et l'entraînement du modèle :

```powershell
python -m unittest discover -s tests -v
```

## Android — API hébergée

L'application Android utilise par défaut l'API HTTPS hébergée :
<https://spamguard.sikapal.org>. Elle fonctionne sur un téléphone en Wi-Fi
ou en 4G, sans serveur sur le PC ni redirection ADB. L'écran vérifie l'état
de l'API et affiche une pastille verte ou rouge. Touchez cette pastille pour
relancer le contrôle.

Le menu ⚙️ permet de configurer l'URL; le préréglage **Serveur hébergé**
réinitialise l'adresse correcte. Après une mise à jour d'une ancienne
installation ayant mémorisé une URL locale, désinstallez l'ancienne version
ou sélectionnez ce préréglage. L'application utilise HTTPS : l'accès HTTP en
clair aux serveurs locaux n'est volontairement pas activé.

## Android — Installation sur un téléphone physique

Pour installer directement l'APK via la ligne de commande :

```powershell
.\android\gradlew.bat -p android :app:installDebug
```

L'APK de débogage est généré dans `android/app/build/outputs/apk/debug/app-debug.apk`.

## Limites

Le corpus d'entraînement contient des SMS anglais. Les résultats peuvent donc
être moins fiables pour des messages en français.

## Android — Historique

L'écran `HistoriqueActivity` affiche les 50 dernières analyses, enregistrées
localement avec `HistoriqueStore`. Après une réponse de l'API, l'application
peut ajouter une entrée avec
`HistoriqueStore.ajouter(context, texte, reponse.spam, reponse.probabilite_spam)`.
Les messages sont conservés dans les préférences privées de l'application.
