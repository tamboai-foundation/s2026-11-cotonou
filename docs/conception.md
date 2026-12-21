# Conception du SI NGoma (F1-15)

NGoma repose sur **11 entités** réparties en trois modules. L'Utilisateur (auteur de tout) et le Média (partagé entre messages, publications et profils) relient les trois modules.

## Module 1 — Utilisateurs et médias (groupe A)

| Entité | Attributs | Relations |
| --- | --- | --- |
| Utilisateur | identifiant (unique), nom, description, creeLe | photoProfil → Média (facultatif) |
| Média | fichier, type (photo / video / fichier), nomFichier, creeLe | proprietaire → Utilisateur |
| Session | ouverteLe | utilisateur → Utilisateur (une seule ligne au plus : l'utilisateur connecté sur ce navigateur) |

## Module 2 — Conversations et messages (groupe B)

| Entité | Attributs | Relations |
| --- | --- | --- |
| Conversation | titre, estGroupe, creeLe, dernierMessageLe | — |
| Participation | epinglee, sourdine, archivee, luJusquA | utilisateur → Utilisateur ; conversation → Conversation |
| Message | texte, envoyeLe, modifieLe, supprime | conversation → Conversation ; auteur → Utilisateur ; reponseA → Message (facultatif) ; piecesJointes → liste de Média |
| Réaction | emoji, creeLe | message → Message ; utilisateur → Utilisateur |

**Pourquoi une Participation ?** Épingler, mettre en sourdine, archiver et « lu » sont des choix personnels : ils appartiennent au lien entre un utilisateur et une conversation, pas à la conversation.

## Module 3 — Publications et interactions (groupe C)

| Entité | Attributs | Relations |
| --- | --- | --- |
| Publication | legende, creeLe, modifieLe | auteur → Utilisateur ; media → Média (facultatif) |
| JaimePublication | creeLe | publication → Publication ; utilisateur → Utilisateur |
| Commentaire | texte, creeLe, modifieLe | publication → Publication ; auteur → Utilisateur ; parent → Commentaire (facultatif : rempli = réponse) |
| JaimeCommentaire | creeLe | commentaire → Commentaire ; utilisateur → Utilisateur |

## Règles de CRUD

| Entité | Créer | Modifier | Supprimer |
| --- | --- | --- | --- |
| Utilisateur | à l'inscription | soi-même : nom, description, photo | soi-même |
| Session | à la connexion | — | à la déconnexion |
| Participation | à la création de la conversation | soi-même : épingler, sourdine, archiver, lu | soi-même (quitter) |
| Message | un participant | l'auteur : le texte | l'auteur : devient « Message supprimé » |
| Réaction | un participant, une par message | l'auteur : change d'emoji | l'auteur |
| Publication | tout utilisateur | l'auteur : la légende | l'auteur |
| Commentaire | tout utilisateur | l'auteur : le texte | l'auteur |
| J'aime | tout utilisateur, un seul | — | l'auteur (retirer) |

**Cascades** : supprimer une publication supprime son média, ses commentaires et ses j'aime ; supprimer un commentaire supprime ses réponses et ses j'aime ; supprimer son compte supprime ses publications, commentaires, j'aime, réactions et participations, ses messages restant affichés « Utilisateur supprimé ».

**Contrôles** : message = texte non vide ou pièce jointe ; publication = légende non vide ; identifiant unique ; un seul j'aime et une seule réaction par personne.

## Choix techniques (TModeler)

- Les dates sont des `IntField` en millisecondes : la doc TModeler (§23.1) déconseille de stocker un horodatage autrement.
- Tous les champs texte et booléens ont un `.default(...)`, obligatoire sur le web (Wasm).
- Les relations facultatives se lisent après `champ.available()`.
- Un seul modèle `Media` pour tous les fichiers, conformément à la doc (§14).
- `DB_VERSION` passe à 3 dans `NGomaCore.kt` (décision T6, ajout du modèle `Session`) : la base locale repart de zéro avec les nouveaux modèles.
- Le modèle `Session` garde l'utilisateur connecté après un rechargement : la doc TModeler (§7) demande que tout ce qui doit survivre soit un modèle, jamais du localStorage écrit à la main.
