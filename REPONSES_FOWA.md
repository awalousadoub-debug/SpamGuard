# Réponses du TP - API hébergée

**Document personnel de FOWA NJAMI MICHELLE ROSEE**

## Membres du groupe

- AWALOU SADOU ITT3-RC
- FOWA NJAMI MICHELLE ROSEE ITT3-IR

## Partie A - Exploration des routes

| Méthode | URL | Corps envoyé (JSON) | Code HTTP reçu | Réponse (JSON) |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"WINNER!! Call now to claim your prize 09061701461"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9999}` |
| POST | `/api/analyser` | `{"texte":"   "}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Les appels Android correspondant à ces routes sont décrits par `SpamApi.java`. La réponse `/api/analyser` est représentée par `AnalysisResponse.java`.

## Partie D - Erreurs réseau

| Situation provoquée | Méthode appelée | Résultat obtenu | Explication |
|---|---|---|---|
| Mode avion sur le Redmi 15C | `onFailure` | `UnknownHostException : Unable to resolve host "spamguard.sikapal.org": No address associated with hostname` | Sans réseau, Android ne peut pas résoudre le nom du serveur |
| Faute de frappe dans le nom de domaine | `onFailure` | Échec DNS : `Could not resolve host` | Le domaine mal orthographié n'a aucune adresse DNS |
| URL en `http://` au lieu de `https://` | `onResponse` après redirection | Le serveur renvoie HTTP 308 vers l'URL HTTPS; le client HTTP suit cette redirection | Le serveur force HTTPS et Retrofit peut suivre la redirection |
| Chemin erroné `api/sant` | `onResponse` | HTTP 404, `{"detail":"Not Found"}` | Le serveur est joignable, mais cette route n'existe pas |
| Texte composé uniquement d'espaces | `onResponse` | HTTP 422, `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` | FastAPI/Pydantic rejette l'entrée après réception de la requête |

Le test mode avion et le test de prédiction ont été réalisés sur le vrai téléphone Redmi 15C. En ligne, la pastille était verte, l'exemple a donné `spam=true` et le temps mesuré était de 599 ms. En mode avion, la pastille est devenue rouge et Logcat a indiqué l'`UnknownHostException` ci-dessus.

Captures prises sur le téléphone :

- `captures/redmi15c-serveur-en-ligne.png`
- `captures/redmi15c-resultat-arnaque.png`
- `captures/redmi15c-mode-avion-hors-ligne.png`
