# Réponses personnelles — Awalou Sadou ITT3-RC

## Partie A — Explorer l'API

API vérifiée depuis le PC :
`https://spamguard.sikapal.org`.

| Méthode | URL | Corps envoyé (JSON) | Code HTTP | Réponse JSON |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"Congratulations! You won a free iPhone. Click here to claim"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9906}` |
| POST | `/api/analyser` avec des espaces | `{"texte":"   "}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Dans Android, `SpamApi` déclare les routes Retrofit. `AnalysisResponse`
représente la réponse de `/api/analyser` et `HealthResponse` celle de
`/api/sante`.

## Parties B et C — Vérifications sur téléphone

Essais effectués sur un téléphone TECNO KG5j connecté au réseau mobile :

- La pastille a affiché **Serveur en ligne**.
- L'analyse de l'exemple d'arnaque a affiché **Arnaque probable**.
- En mode avion, la pastille a affiché **Serveur hors ligne**.
- Après désactivation du mode avion et actualisation de la pastille, le
  serveur est revenu en ligne.

Captures de cet appareil :

- `captures/tecno-kg5j/serveur-en-ligne-analyse-spam.png`
- `captures/tecno-kg5j/serveur-hors-ligne-mode-avion.png`

Le manifeste conserve la permission `INTERNET`. L'application utilise HTTPS
et ne nécessite ni serveur local sur le PC ni `adb reverse`.

## Partie D — Comprendre les erreurs réseau

| Situation | Méthode | Résultat observé ou attendu | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | Sur le TECNO, la pastille devient rouge (« Serveur hors ligne »). Le nom et le message exacts de l'exception n'ont pas été conservés dans le journal de ce test. | Sans réseau, la requête ne peut pas atteindre l'API. |
| Faute de frappe dans le nom de domaine | `onFailure` attendu | `UnknownHostException` attendu; essai à confirmer sur l'appareil pour relever le message exact. | Android ne peut pas résoudre le nom d'hôte incorrect. |
| URL `http://` au lieu de `https://` | Réponse/redirect HTTP | Le serveur redirige HTTP vers HTTPS (HTTP 308 vérifié depuis le PC). Le comportement final de la requête Android dépend du suivi de cette redirection. | Le serveur impose l'accès sécurisé HTTPS. |
| Chemin erroné `api/sant` | `onResponse` | HTTP 404 (`Not Found`), vérifié depuis le PC. | Le serveur répond, mais cette route n'existe pas. |
| Texte uniquement composé d'espaces | `onResponse` | HTTP 422 et `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}`, vérifié depuis le PC. | L'API reçoit la requête mais rejette le texte à la validation. |

Dans l'application normale, `MainActivity` et `SpamViewModel` empêchent
l'envoi du texte vide avant l'appel réseau. Pour reproduire le dernier cas par
Android, il faut appeler temporairement le repository sans ces validations,
puis restaurer le code.

## Questions de compréhension

1. Seule l'URL de base Retrofit change parce que les routes et le contrat JSON
   restent identiques. Les modèles, le ViewModel et l'interface restent donc
   compatibles avec le serveur hébergé.
2. `10.0.2.2` est une adresse spéciale de l'émulateur Android Studio qui
   désigne le PC hôte. Elle ne désigne pas le PC depuis un téléphone réel.
3. `onFailure` signifie qu'aucune réponse HTTP exploitable n'a été reçue;
   404 et 422 sont des réponses HTTP reçues dans `onResponse`.
4. L'API hébergée utilise HTTPS. La permission `INTERNET` reste nécessaire,
   mais la configuration Android destinée au HTTP local n'est plus requise.

---

# Contenu fusionné — REPONSES.md

# NOM DU MEMBRE: AWALOU SADOU ITT3-RC

# Réponses — Partie finale SpamGuard

Exercice individuel — état de l'API hébergée vérifié le 9 décembre 2026.

## Partie A — Explorer l'API

Endpoint vérifié depuis l'environnement de travail :
`https://spamguard.sikapal.org`.

| Méthode | URL | Corps envoyé (JSON) | Code HTTP | Réponse JSON |
|---|---|---|---:|---|
| GET | `/api/sante` | Aucun | 200 | `{"statut":"ok"}` |
| GET | `/api/modele` | Aucun | 200 | `{"algorithme":"Naive Bayes","exactitude":0.9874,"precision_spam":0.9927,"rappel_spam":0.9128,"f1_spam":0.951,"nb_entrainement":4459,"nb_test":1115,"date_entrainement":"2026-11-11 19:17"}` |
| POST | `/api/analyser` | `{"texte":"Congratulations! You won a free iPhone. Click here to claim"}` | 200 | `{"spam":true,"label":"spam","probabilite_spam":0.9906}` |
| POST | `/api/analyser` (texte composé d'espaces) | `{"texte":"   "}` | 422 | `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}` |

Dans le projet Android, `SpamApi` déclare les routes Retrofit, et
`AnalysisResponse` représente le JSON renvoyé par `/api/analyser`.
`HealthResponse` représente la réponse de `/api/sante`.

## Partie D — Comprendre les erreurs réseau

Le résultat exact de `onFailure` (nom et message de l'exception) dépend du
téléphone, du réseau et de la version Android. La colonne ci-dessous indique
le résultat attendu selon la nature du test; relever le texte exact dans le
Snackbar et Logcat lors de l'essai sur l'appareil avant de remettre le
tableau.

| Situation | Méthode attendue | Erreur ou réponse attendue | Explication |
|---|---|---|---|
| Téléphone en mode avion | `onFailure` | Exception réseau, souvent `UnknownHostException` ou `SocketTimeoutException`; texte exact à relever sur l'appareil. | Le téléphone ne peut pas résoudre le nom du serveur ni établir une connexion. |
| Faute de frappe dans le nom de domaine | `onFailure` | `UnknownHostException` (message exact selon Android). | Le nom d'hôte erroné ne peut pas être résolu par DNS. |
| URL `http://` au lieu de `https://` | `onFailure` | Refus du trafic HTTP en clair par la politique réseau Android; exception et message exacts à relever. | Cette version de l'application n'autorise que HTTPS pour les appels réseau. |
| Chemin erroné dans `ApiService` (`api/sant`) | `onResponse` | HTTP 404, par exemple `Erreur HTTP 404 (Not Found)`. | La connexion au serveur aboutit, qui répond que la route demandée n'existe pas. |
| Analyse d'espaces envoyée sans validation côté app | `onResponse` | HTTP 422, `Erreur HTTP 422 (Unprocessable Entity)`. Le corps API est `{"status":422,"message":"Le texte doit contenir entre 1 et 1000 caractères."}`. | Le serveur reçoit le JSON, mais refuse le texte après validation. |

Dans l'application, `MainActivity` et `SpamViewModel` rejettent le texte
composé d'espaces avant l'appel réseau. Pour reproduire le dernier cas,
appeler temporairement le repository sans passer par ces validations (ou les
désactiver temporairement), vérifier l'erreur HTTP 422, puis restaurer les
validations.
