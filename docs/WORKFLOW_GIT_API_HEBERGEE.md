# Point de retour et intégration Git — API hébergée

Toutes les commandes ci-dessous sont à lancer dans PowerShell, depuis la
racine du dépôt. Elles n'exécutent ni `reset --hard` ni suppression de fichiers.

## Point de retour créé

Au 9 décembre 2026, la branche active était `feature/android-historique`,
avec des modifications locales préexistantes et les changements de l'exercice
final. Pour protéger ce travail avant toute opération de branche :

- La branche `backup/avant-api-hebergee-20261209` pointe vers le commit
  `eef4fb2` (`build(android): add Gradle wrapper and launch instructions`).
  Elle protège l'état **committé** de cette branche.
- Le stash nommé `checkpoint complet avant integration API hebergee 2026-12-09`
  conserve la copie initiale du worktree et de l'index avec les changements
  locaux, y compris les fichiers non suivis.
- Un second stash nommé `checkpoint final travail API hebergee 2026-12-09`
  conserve l'état complet après la préparation du code, des réponses et des
  documents. Il est réappliqué dans le worktree et reste disponible.

Les sauvegardes stash sont faites **sans** `pop`; elles ne retirent donc pas
les fichiers actuels et demeurent disponibles pour restauration.

Vérifier ces points de sauvegarde :

```powershell
git status --short --branch
git show -s --oneline backup/avant-api-hebergee-20261209
git stash list
git stash show --stat --include-untracked 'stash@{0}'
```

Ne pas supprimer cette entrée avec `git stash drop` avant que la PR soit
fusionnée et que le travail soit vérifié.

## Attention à l'état actuel des branches

La branche de travail actuelle est `feature/android-historique`. Elle n'est
pas une branche propre issue de `develop` : son historique contient trois
commits qui ne sont pas dans `origin/develop`, et le worktree contient des
modifications de tâches antérieures mélangées aux changements de l'exercice
final.

Par conséquent, ne pas créer la PR de l'exercice directement depuis cette
branche et ne pas appliquer tout le stash sur la nouvelle branche : cela
risquerait d'inclure les modifications Android Historique et les autres
changements locaux dans la PR API hébergée.

Les éléments de l'exercice final à intégrer sur une branche propre sont :

- `android/app/src/main/java/com/supptic/spamguard/network/RetrofitClient.java` :
  URL HTTPS hébergée par défaut.
- `android/app/src/main/java/com/supptic/spamguard/data/SpamRepository.java` :
  détails d'erreur réseau et journalisation Logcat.
- `android/app/src/main/java/com/supptic/spamguard/ui/MainActivity.java` et
  `android/app/src/main/res/layout/activity_main.xml` : pastille d'état,
  actualisation à `onResume` et au toucher.
- `android/app/src/main/AndroidManifest.xml` et
  `android/app/src/main/res/xml/network_security_config.xml` : icône de
  l'application et retrait de la configuration HTTP locale; conserver la
  permission `INTERNET`.
- `android/app/src/main/res/values/strings.xml`, `README.md` et
  `REPONSES.md` : libellés, réponses et documentation.

Sur `develop`, `HealthResponse`, la route santé dans `SpamApi`, ainsi que
`getHealth()` et son état dans `SpamRepository`/`SpamViewModel` sont déjà
présents. Il faut donc les réutiliser plutôt que créer une deuxième chaîne
MVVM.

## Préparer une branche d'exercice propre

Lorsque les changements locaux doivent être mis de côté pour basculer sans
risque, les sauvegarder à nouveau :

```powershell
git status --short --branch
git stash push --include-untracked -m "WIP avant branche API hebergee"
git stash list
git status --short --branch
```

Le worktree doit être propre avant de changer de branche. Le stash complet
contient des modifications mélangées : **ne pas faire `git stash pop` sur
`feature/api-hebergee`**. Utiliser le code sauvegardé comme référence et
transférer uniquement les lignes et fichiers de la liste ci-dessus, puis
inspecter chaque diff. Cela maintient les changements de l'ancienne branche
à l'écart de la PR finale.

Actualiser `develop`, puis créer la branche demandée par le sujet :

```powershell
git fetch origin
git switch develop
git pull --ff-only origin develop
git switch -c feature/api-hebergee
```

`--ff-only` empêche Git de créer silencieusement un commit de fusion local
si `develop` a divergé. Si la dernière commande indique que la branche existe
déjà, ne pas la supprimer : vérifier son état avec `git branch -avv` et
`git status`.

Après avoir transféré le code du sujet et terminé les essais sur le téléphone :

```powershell
git status --short --branch
git diff --check
git diff
```

Vérifier que le diff ne contient pas les changements de l'historique Android
ni de fichiers personnels. Ajouter les fichiers du sujet explicitement (ne
pas employer `git add .` dans ce worktree) :

```powershell
git add README.md REPONSES.md
git add android/app/src/main/AndroidManifest.xml
git add android/app/src/main/java/com/supptic/spamguard/data/SpamRepository.java
git add android/app/src/main/java/com/supptic/spamguard/network/RetrofitClient.java
git add android/app/src/main/java/com/supptic/spamguard/ui/MainActivity.java
git add android/app/src/main/res/layout/activity_main.xml
git add android/app/src/main/res/values/strings.xml
git add android/app/src/main/res/xml/network_security_config.xml
```

Git enregistre la suppression de `network_security_config.xml` lorsqu'il est
ajouté avec son ancien chemin. Si `docs/COMMANDES_SPAMGUARD.md` est
volontairement mis à jour dans cette tâche, l'ajouter explicitement aussi.

Relire ce qui sera réellement committé :

```powershell
git diff --cached --check
git diff --cached --stat
git diff --cached
```

Puis compiler, corriger toute erreur, et enregistrer seulement les fichiers
vérifiés :

```powershell
.\android\gradlew.bat -p android :app:assembleDebug
git commit -m "feat(android): utiliser l'API SpamGuard hébergée"
git status --short --branch
```

Publier la branche et ouvrir la pull request vers `develop` :

```powershell
git push -u origin feature/api-hebergee
```

Dans GitHub, créer une PR **`feature/api-hebergee` → `develop`**, joindre
`REPONSES.md` et les deux captures prises sur un vrai téléphone (pastille
verte en ligne et pastille rouge en mode avion). Une build locale ne remplace
pas ces captures.

Après la fusion de la PR, actualiser `develop`. Ne supprimer la branche
distante qu'après avoir confirmé que la PR est bien fusionnée :

```powershell
git switch develop
git pull --ff-only origin develop
git branch -d feature/api-hebergee
git push origin --delete feature/api-hebergee
```

## Restaurer le travail sauvegardé

Pour consulter l'état committé de sauvegarde sans toucher au worktree actuel :

```powershell
git worktree add ..\SpamGuard-retour backup/avant-api-hebergee-20261209
```

Ce nouveau dossier contient le commit `eef4fb2`; il ne contient pas les
modifications locales sauvegardées dans le stash. Pour consulter ou récupérer
ces dernières, commencer par inspecter l'entrée par son **message** dans
`git stash list`, puis, uniquement dans le worktree d'origine propre et sur
la branche d'origine, appliquer le stash voulu :

```powershell
git stash list
git stash show --stat --include-untracked 'stash@{N}'
git stash apply --index 'stash@{N}'
```

Remplacer `N` par l'indice affiché pour le stash nommé. Ne pas utiliser
`git stash pop` avant la fin de la vérification : `apply` conserve le point
de sauvegarde. En cas de conflit, arrêter et examiner `git status`; ne pas
résoudre en effaçant les fichiers.
