# Journal des décisions — NGoma (équipe Cotonou)

Chaque décision importante est notée ici avec sa date, sa raison et son statut.
Règle : on ne supprime jamais une décision ; si elle change, on ajoute une nouvelle ligne qui la remplace.

Statuts : **À trancher** · **Adoptée** · **Remplacée**

## Synthèse

| N° | Sujet | Choix retenu | Statut | Date |
| --- | --- | --- | --- | --- |
| D1 | Mot de passe | Identifiant seul en M1 | Adoptée | 08/12/2026 |
| D2 | Conversations de groupe | Gérées dès maintenant | Adoptée | 08/12/2026 |
| D3 | Message supprimé | Mention « Message supprimé »  | Adoptée | 08/12/2026 |
| D4 | Compte supprimé | Messages conservés, signés « Utilisateur supprimé » | Adoptée | 08/12/2026 |
| D5 | Réactions | Une seule par personne et par message  | Adoptée | 08/12/2026 |
| D6 | Réponses aux commentaires | Un seul niveau | Adoptée | 08/12/2026 |
| D7 | Médias | TModeler garde la référence du média (nom, type) ; fichier affiché pendant la visite | Adoptée | 08/12/2026 |
| T1 | Dates | Nombre en millisecondes (`IntField`) | Adoptée | 01/12/2026 |
| T2 | Fichiers | Un seul modèle `Media` partagé | Adoptée | 01/12/2026 |
| T3 | Choix personnels dans une conversation | Entité `Participation` | Adoptée | 01/12/2026 |
| T4 | Réponse à un commentaire | `Commentaire` avec un champ `parent` | Adoptée | 01/12/2026 |
| T5 | Base locale | `DB_VERSION` passe à 2 avec les nouveaux modèles | Remplacée par T6 | 01/12/2026 |
| T6 | Session de connexion | Modèle `Session` ; `DB_VERSION` passe à 3 | Adoptée | 03/12/2026 |
| T7 | Accès aux données | Toujours dans `TGate.data`, jamais de fonction « i » (`isave`…) | Adoptée | 03/12/2026 |
| T8 | Échanges React ↔ Kotlin | JSON + callback ; erreurs en codes stables | Adoptée | 03/12/2026 |
| T9 | Filtre booléen | Messages supprimés écartés en Kotlin, pas dans la requête | Adoptée | 08/12/2026 |
| O1 | Organisation | Trois groupes A, B, C ; un adjoint technique | Adoptée | 01/12/2026 |
| O2 | Test Git (F1-09) | Ligne ajoutée au README racine | Adoptée | 30/11/2026 |

---

## Les 7 décisions fonctionnelles (adoptées le 08/12/2026)

### D1 — Mot de passe
- **Question** : stocke-t-on un mot de passe, ou garde-t-on la connexion par simple identifiant comme en mode démo ?
- **Options** : (a) identifiant seul ; (b) mot de passe haché (TModeler propose `TPassword`, PBKDF2).
- **Proposition** : (a) pour le module 1, la sécurité étant l'objet d'un module ultérieur.
- **Impact** : (b) ajoute un champ au modèle Utilisateur et un écran de saisie.
- **Décision** : (a) identifiant seul, sans mot de passe, pour le module 1.
- **Raison** : le module 1 porte sur la conception du SI ; l'authentification sera traitée avec la formation Cybersécurité (hachage avec `TPassword`). Limite assumée : quiconque connaît un identifiant peut se connecter sur ce navigateur.
- **Date** : 08/12/2026

### D2 — Conversations de groupe
- **Question** : gère-t-on dès maintenant les conversations à plusieurs ? La maquette en montre une (« Équipe NGoma »).
- **Proposition** : oui. Le modèle `Participation` le permet sans travail supplémentaire (champ `estGroupe` et `titre` dans Conversation).
- **Décision** : oui, les conversations de groupe sont gérées.
- **Raison** : `Participation` les permet sans travail supplémentaire. Dans le code : « + Nouveau » avec le nom d'un utilisateur ouvre une discussion à deux (ou réutilise l'existante) ; avec un autre titre, il crée un groupe.
- **Date** : 08/12/2026

### D3 — Message supprimé
- **Question** : efface-t-on vraiment le message, ou affiche-t-on « Message supprimé » ?
- **Proposition** : la mention (champ `supprime` dans Message), pour ne pas casser les réponses qui citent ce message.
- **Décision** : le message reste affiché « Message supprimé » (champ `supprime`), son texte est vidé et ses réactions retirées.
- **Raison** : ne pas casser les réponses qui citent ce message et garder la conversation compréhensible.
- **Date** : 08/12/2026

### D4 — Compte supprimé
- **Question** : quand un utilisateur supprime son compte, que deviennent ses messages dans les conversations des autres ?
- **Options** : (a) conservés, signés « Utilisateur supprimé » ; (b) supprimés aussi.
- **Proposition** : (a), pour que les conversations des autres restent compréhensibles. Ses publications, commentaires, j'aime et réactions sont supprimés.
- **Décision** : (a) les messages sont conservés et signés « Utilisateur supprimé » ; publications, commentaires, j'aime, réactions, participations et session sont supprimés.
- **Raison** : les conversations des autres restent lisibles ; le reste appartient au compte supprimé (cascade dans `ExportsCompte.kt`).
- **Date** : 08/12/2026

### D5 — Réactions
- **Question** : une seule réaction par personne et par message, ou plusieurs emojis différents ?
- **Proposition** : une seule ; réagir à nouveau remplace l'emoji.
- **Décision** : une réaction par personne et par message : un autre emoji remplace l'ancien, le même emoji la retire.
- **Raison** : affichage simple et règle facile à comprendre ; appliquée dans `ExportsMessagerie.kt`.
- **Date** : 08/12/2026

### D6 — Profondeur des réponses aux commentaires
- **Question** : une réponse peut-elle elle-même recevoir une réponse ?
- **Proposition** : un seul niveau, plus simple à afficher. Le modèle (`parent`) permet plusieurs niveaux ; la limite sera appliquée dans le pont `VideoBridge`.
- **Décision** : un seul niveau : une réponse à une réponse est rattachée au commentaire principal.
- **Raison** : affichage simple ; le modèle (`parent`) garde la possibilité de plusieurs niveaux plus tard.
- **Date** : 08/12/2026

### D7 — Taille des médias
- **Question** : fixe-t-on une taille maximale pour les photos et vidéos ?
- **Contexte** : sur le web, le stockage local du navigateur est limité ; la doc TModeler propose les options `maxDuration`, `maxWidth`, `maxHeight` sur les champs média.
- **Proposition** : une limite, par exemple 20 Mo par vidéo, contrôlée avant l'enregistrement.
- **Décision** : TModeler enregistre la référence du média (nom, type, propriétaire) ; la photo ou la vidéo s'affiche pendant la visite. Une pièce jointe de message se limite au nom du fichier.
- **Raison** : sur le web, le stockage du navigateur limite un fichier à 256 Kio (doc TModeler Web §18) ; stocker les fichiers demandera un serveur. Remplace la proposition « limite de 20 Mo », impossible à tenir dans le navigateur.
- **Date** : 08/12/2026

---

## Décisions techniques déjà prises (modèles F1-15)

- **T1 — Dates en millisecondes** (`IntField`) : la doc TModeler (§23.1) recommande un `IntField` pour un horodatage ; un nombre à virgule peut décaler l'heure.
- **T2 — Un seul modèle Media** : recommandé par la doc TModeler (§14) ; un message porte une liste de médias, une publication un seul.
- **T3 — Participation** : épingler, sourdine, archiver et « lu » sont des choix personnels, propres au lien entre un utilisateur et une conversation.
- **T4 — Réponse = Commentaire avec parent** : évite une entité « Réponse » qui dupliquerait Commentaire.
- **T5 — DB_VERSION = 2** : la base locale repart de zéro avec les nouveaux modèles (doc TModeler §23.1).


## Décisions techniques de la F1-16

- **T6 — Modèle Session** (03/12/2026) : la doc TModeler (§7) demande que tout ce qui survit à un rechargement soit un modèle, jamais du stockage écrit à la main. Nouveau modèle, donc `DB_VERSION` passe à 3 : chaque navigateur repart d'une base vide.
- **T7 — TGate obligatoire** (03/12/2026, rappel Foundation du 02/12) : chaque lecture et écriture passe par `TGate.data { … }` ; `isave`, `idelete`, `ibuild` sont interdits. `createNote` a été corrigé dans `NGomaCore.kt`.
- **T8 — Contrat React ↔ Kotlin** (03/12/2026) : chaque fonction exportée reçoit un callback et renvoie du JSON ; une erreur est un code stable (`PAS_AUTEUR`, `PAS_PARTICIPANT`, `IDENTIFIANT_PRIS`…). `TGate.dataResult`, fonction *suspend*, ne peut pas être appelée depuis une fonction exportée (incident I10).
- **T9 — Filtre booléen** (08/12/2026) : le moteur de requêtes du navigateur n'applique pas `supprime eq false` (incident I14). Les messages d'une conversation sont lus, puis les supprimés écartés en Kotlin ; acceptable car une conversation contient peu de messages.

## Décisions d'organisation

- **O1 — Groupes** (réunion du 01/12/2026) : A Utilisateurs (pilote Ezechiel, adjoint technique), B Conversations et messages (pilote Stéphane AMAVI), C Publications et interactions (pilote Mamadou HAIDARA) ; Team Lead : Orlando DINANG KWAYEP CHIMEU.
- **O2 — Test Git** (30/11/2026) : chacun ajoute sa ligne à la fin du README racine, comme le demande la consigne F1-09.
