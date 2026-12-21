# Journal des incidents — NGoma (équipe Cotonou)

Chaque problème rencontré, sa cause et sa solution. Avant de demander de l'aide, cherchez ici : la réponse y est peut-être déjà.

| N° | Date | Problème | Statut |
| --- | --- | --- | --- |
| I1 | 30/11/2026 | `npm run core:build` échoue avec le message « 27.0.1.1 » | Résolu |
| I2 | 30/11/2026 | README racine vu comme « binaire » par Git | Résolu |
| I3 | 30/11/2026 | Avertissement npm sur les scripts d'installation d'esbuild | Sans effet |
| I4 | 01/12/2026 | Conflit entre deux PR de Test Git | Résolu |
| I5 | 01/12/2026 | npm run core:build échoue avec le message FAILURE: Build failed with an exception. | Résolu |
| I6 | 02/12/2026 | Branche de Test Git trop ancienne : conflit impossible (PR #8) | Résolu |
| I7 | 02/12/2026 | Mauvais nom dans un message de commit après fusion | Accepté |
| I8 | 02/12/2026 | Ligne ajoutée au README du dossier web au lieu du README racine | Résolu |
| I9 | 03/12/2026 | Pull lancé sur une branche déjà fusionnée et supprimée | Résolu |
| I10 | 03/12/2026 | Build en échec : `dataResult` est une fonction suspend | Résolu |
| I11 | 03/12/2026 | PowerShell : lignes `set` sans effet, commandes qui continuent après un échec | Résolu |
| I12 | 03/12/2026 | `gradle.properties` propre à un poste envoyé dans une PR | Résolu |
| I13 | 03/12/2026 | Branche créée depuis un develop pas à jour | Résolu |
| I14 | 07/12/2026 | Liste des conversations : « Aucun message », pas de non lus | Résolu |
| I15 | 07/12/2026 | `Unresolved reference: add` sur la liste des pièces jointes | Résolu |

---

### I1 — Build impossible avec Java 27
- **Symptôme** : `npm run core:build` affiche `BUILD FAILED`, avec seulement `27.0.1.1` sous « What went wrong ».
- **Cause** : Gradle 8.13 et Kotlin ne reconnaissent pas Java 27, trop récent.
- **Solution** : installer le JDK 21 (Eclipse Temurin), puis, dans chaque nouvelle invite de commandes, avant le build :
  ```
  set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.13.10002-hotspot"
  set "PATH=%JAVA_HOME%\bin;%PATH%"
  ```
  Vérifier le nom exact du dossier avec `dir "C:\Program Files\Eclipse Adoptium"`.
- **Leçon** : préférer les versions LTS (21) aux toutes dernières versions.

### I2 — README rendu « binaire » par PowerShell
- **Symptôme** : sur GitHub, les PR #8 et #10 montraient tout le README modifié ; une ligne s'affichait « T e s t G i t » ; Git indiquait `Binary files differ`.
- **Cause** : une ligne avait été ajoutée avec `echo "..." >> README.md` dans PowerShell, qui écrit en UTF-16 avec des caractères nuls.
- **Solution** : PR #11 (fusionnée le 30/11/2026) : ligne retapée dans le Bloc-notes, fichier enregistré en UTF-8.
- **Leçon** : modifier les fichiers texte uniquement avec le Bloc-notes ou VS Code, jamais avec `echo` dans PowerShell.

### I3 — Avertissement esbuild à l'installation
- **Symptôme** : `npm install` affiche `npm warn install-scripts ... esbuild`.
- **Cause** : npm n'exécute plus automatiquement certains scripts d'installation.
- **Solution** : aucune action nécessaire, l'application fonctionne. Si `npm run dev` échoue sur esbuild, l'autoriser avec la commande proposée par npm.

### I4 — Conflit entre PR de Test Git
- **Symptôme** : PR #13 (David) bloquée par un conflit après la fusion de la PR #12 (Anderson).
- **Cause** : les deux ajoutaient une ligne au même endroit du README.
- **Solution** : bouton « Resolve conflicts » sur GitHub, « Accept both changes », suppression des marqueurs, « Mark as resolved », puis fusion.
- **Leçon** : fusionner les PR une par une ; l'auteur suivant récupère develop avant de pousser.

### I5 — npm bloqué sur un poste
- **Symptôme** : npm ne s'installe pas ou ne s'exécute pas correctement (poste de Mamadou HAIDARA).
- **Pistes** : antivirus qui bloque npm, mauvais dossier (`objectif-1-messagerie\web`), clonage incomplet.
- **Solution** : À REMPLIR PAR MAMADOU (ce qui a débloqué npm sur son poste, en une phrase)
- **Leçon** : À REMPLIR PAR MAMADOU

### I6 — Branche de Test Git trop ancienne
- **Symptôme** : la PR #8 affichait un README vide dans l'éditeur de conflits.
- **Cause** : branche créée depuis un develop très ancien.
- **Solution** : nouvelle branche depuis develop à jour, PR #15 ; PR #8 fermée.
- **Leçon** : faire un pull sur develop juste avant de créer une branche.

### I7 — Mauvais nom dans un message de commit
- **Symptôme** : commit de David signé « Awa Zongo » dans son message.
- **Solution** : PR validée avec un commentaire explicatif ; on ne réécrit jamais l'historique partagé.

### I8 — Ligne ajoutée au mauvais README
- **Cause** : confusion entre `README.md` racine et `objectif-1-messagerie/web/README.md`.
- **Solution** : ligne déplacée dans le README racine, comme le demande la F1-09.

### I9 — Pull sur une branche supprimée
- **Symptôme** : « no such ref was fetched » après la fusion de la PR #16.
- **Cause** : pull lancé sur la branche de la PR, supprimée sur GitHub après fusion.
- **Solution** : double-clic sur develop, puis pull. **Leçon** : toujours faire le pull sur develop.

### I10 — `dataResult` est une fonction suspend
- **Symptôme** : `Suspend function 'dataResult' should be called only from a coroutine or another suspend function`.
- **Cause** : `TGate.dataResult` attend le moteur ; une fonction exportée vers React ne peut pas attendre.
- **Solution** : paquet v2 — `TGate.data { … }` et réponse par callback (décision T8). Si l'erreur revient, le fichier copié vient de l'ancien paquet.

### I11 — PowerShell au lieu de cmd
- **Symptôme** : build en échec ; `sync:core` et `dev` lancés malgré BUILD FAILED.
- **Cause** : les lignes `set` ne fonctionnent pas dans PowerShell (invite « PS »), qui enchaîne aussi les commandes.
- **Solution** : ouvrir cmd (taper `cmd` dans la barre d'adresse de l'Explorateur) ; lancer `core:build` seul.

### I12 — Configuration d'un poste dans une PR
- **Symptôme** : la PR #20 contenait `core/gradle.properties` (Java d'Android Studio, chemin du poste de Mamadou).
- **Solution** : PR #21 qui retire le fichier ; le réglage va dans `C:\Users\<nom>\.gradle\gradle.properties`.
- **Leçon** : relire « Files changed » avant chaque fusion.

### I13 — Branche partie d'un develop pas à jour
- **Symptôme** : la PR #20 comptait 15 fichiers, dont 4 modèles déjà fusionnés.
- **Solution** : sans effet (fichiers identiques). **Leçon** : pull avant chaque branche.

### I14 — Filtre booléen ignoré par le navigateur
- **Symptôme** : « Aucun message » sous chaque conversation, aucun badge de non lus.
- **Cause** : la requête `(m.supprime eq false)` ne renvoie rien avec le moteur web.
- **Solution** : lire les messages de la conversation, puis écarter les supprimés en Kotlin (décision T9).

### I15 — `add` sur une liste TModeler
- **Symptôme** : `Unresolved reference: add` sur `msg.piecesJointes_.add(media)`.
- **Cause** : la valeur d'un `ListField` se lit mais ne se modifie pas ainsi.
- **Solution** : `msg.piecesJointes_ = listOf(media)` (une pièce jointe par message).

---

## Modèle pour un nouvel incident

```
### I? — Titre court
- **Date** :
- **Qui** :
- **Symptôme** : ce qu'on voit (capture, message d'erreur exact)
- **Cause** :
- **Solution** :
- **Leçon** :
```
