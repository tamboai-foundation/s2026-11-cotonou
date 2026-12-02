# Journal des incidents — NGoma (équipe Cotonou)

Chaque problème rencontré, sa cause et sa solution. Avant de demander de l'aide, cherchez ici : la réponse y est peut-être déjà.

| N° | Date | Problème | Statut |
| --- | --- | --- | --- |
| I1 | 30/11/2026 | `npm run core:build` échoue avec le message « 27.0.1.1 » | Résolu |
| I2 | 30/11/2026 | README racine vu comme « binaire » par Git | Résolu |
| I3 | 30/11/2026 | Avertissement npm sur les scripts d'installation d'esbuild | Sans effet |
| I4 | 01/12/2026 | Conflit entre deux PR de Test Git | Résolu |
| I5 | 01/12/2026 | npm bloqué sur un poste (antivirus suspecté) | En cours |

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
- **Solution** : … (à compléter)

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
