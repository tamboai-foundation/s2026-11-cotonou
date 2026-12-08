# Journal des décisions — NGoma (équipe Cotonou)

Chaque décision importante est notée ici avec sa date, sa raison et son statut.
Règle : on ne supprime jamais une décision ; si elle change, on ajoute une nouvelle ligne qui la remplace.

Statuts : **À trancher** · **Adoptée** · **Remplacée**

## Synthèse

| N° | Sujet | Choix retenu | Statut | Date |
| --- | --- | --- | --- | --- |
| D1 | Mot de passe | Identifiant seul en M1 (proposition) | Adoptée | 08/12/2026 |
| D2 | Conversations de groupe | Gérées dès maintenant (proposition) | À trancher | |
| D3 | Message supprimé | Mention « Message supprimé » (proposition) | À trancher | |
| D4 | Compte supprimé | Messages conservés, signés « Utilisateur supprimé » (proposition) | À trancher | |
| D5 | Réactions | Une seule par personne et par message (proposition) | À trancher | |
| D6 | Réponses aux commentaires | Un seul niveau (proposition) | À trancher | |
| D7 | Taille des médias | Limite à fixer, par exemple 20 Mo par vidéo (proposition) | À trancher | |
| T1 | Dates | Nombre en millisecondes (`IntField`) | Adoptée | 01/12/2026 |
| T2 | Fichiers | Un seul modèle `Media` partagé | Adoptée | 01/12/2026 |
| T3 | Choix personnels dans une conversation | Entité `Participation` | Adoptée | 01/12/2026 |
| T4 | Réponse à un commentaire | `Commentaire` avec un champ `parent` | Adoptée | 01/12/2026 |
| T5 | Base locale | `DB_VERSION` passe à 2 avec les nouveaux modèles | Adoptée | 01/12/2026 |
| O1 | Organisation | Trois groupes A, B, C ; un adjoint technique | Adoptée | 01/12/2026 |
| O2 | Test Git (F1-09) | Ligne ajoutée au README racine | Adoptée | 30/11/2026 |

---

## Les 7 décisions fonctionnelles à trancher

### D1 — Mot de passe
- **Question** : stocke-t-on un mot de passe, ou garde-t-on la connexion par simple identifiant comme en mode démo ?
- **Options** : (a) identifiant seul ; (b) mot de passe haché (TModeler propose `TPassword`, PBKDF2).
- **Proposition** : (a) pour le module 1, la sécurité étant l'objet d'un module ultérieur.
- **Impact** : (b) ajoute un champ au modèle Utilisateur et un écran de saisie.
- **Décision** : … — **Raison** : … — **Date** : …

### D2 — Conversations de groupe
- **Question** : gère-t-on dès maintenant les conversations à plusieurs ? La maquette en montre une (« Équipe NGoma »).
- **Proposition** : oui. Le modèle `Participation` le permet sans travail supplémentaire (champ `estGroupe` et `titre` dans Conversation).
- **Décision** : … — **Raison** : … — **Date** : …

### D3 — Message supprimé
- **Question** : efface-t-on vraiment le message, ou affiche-t-on « Message supprimé » ?
- **Proposition** : la mention (champ `supprime` dans Message), pour ne pas casser les réponses qui citent ce message.
- **Décision** : … — **Raison** : … — **Date** : …

### D4 — Compte supprimé
- **Question** : quand un utilisateur supprime son compte, que deviennent ses messages dans les conversations des autres ?
- **Options** : (a) conservés, signés « Utilisateur supprimé » ; (b) supprimés aussi.
- **Proposition** : (a), pour que les conversations des autres restent compréhensibles. Ses publications, commentaires, j'aime et réactions sont supprimés.
- **Décision** : … — **Raison** : … — **Date** : …

### D5 — Réactions
- **Question** : une seule réaction par personne et par message, ou plusieurs emojis différents ?
- **Proposition** : une seule ; réagir à nouveau remplace l'emoji.
- **Décision** : … — **Raison** : … — **Date** : …

### D6 — Profondeur des réponses aux commentaires
- **Question** : une réponse peut-elle elle-même recevoir une réponse ?
- **Proposition** : un seul niveau, plus simple à afficher. Le modèle (`parent`) permet plusieurs niveaux ; la limite sera appliquée dans le pont `VideoBridge`.
- **Décision** : … — **Raison** : … — **Date** : …

### D7 — Taille des médias
- **Question** : fixe-t-on une taille maximale pour les photos et vidéos ?
- **Contexte** : sur le web, le stockage local du navigateur est limité ; la doc TModeler propose les options `maxDuration`, `maxWidth`, `maxHeight` sur les champs média.
- **Proposition** : une limite, par exemple 20 Mo par vidéo, contrôlée avant l'enregistrement.
- **Décision** : … — **Raison** : … — **Date** : …

---

## Décisions techniques déjà prises (modèles F1-15)

- **T1 — Dates en millisecondes** (`IntField`) : la doc TModeler (§23.1) recommande un `IntField` pour un horodatage ; un nombre à virgule peut décaler l'heure.
- **T2 — Un seul modèle Media** : recommandé par la doc TModeler (§14) ; un message porte une liste de médias, une publication un seul.
- **T3 — Participation** : épingler, sourdine, archiver et « lu » sont des choix personnels, propres au lien entre un utilisateur et une conversation.
- **T4 — Réponse = Commentaire avec parent** : évite une entité « Réponse » qui dupliquerait Commentaire.
- **T5 — DB_VERSION = 2** : la base locale repart de zéro avec les nouveaux modèles (doc TModeler §23.1).

## Décisions d'organisation

- **O1 — Groupes** (réunion du 01/12/2026) : A Utilisateurs (pilote Ezechiel, adjoint technique), B Conversations et messages (pilote Stéphane AMAVI), C Publications et interactions (pilote Mamadou HAIDARA) ; Team Lead : Orlando DINANG KWAYEP CHIMEU.
- **O2 — Test Git** (30/11/2026) : chacun ajoute sa ligne à la fin du README racine, comme le demande la consigne F1-09.
