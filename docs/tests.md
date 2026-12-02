# Fiche de tests — F1-16 (connexion des modèles aux écrans)

Chaque groupe teste **le module d'un autre groupe** (tests croisés) avec deux comptes, par exemple « awa » et « kofi ».
Remplir les colonnes « Obtenu » et « Statut » (OK / Bug) ; un bug = une ligne dans incidents.md ou une correction dans une PR.

Testeurs : module A testé par le groupe C · module B testé par le groupe A · module C testé par le groupe B.

## Module A — Utilisateurs

| N° | Action | Résultat attendu | Obtenu | Statut | Testeur | Date |
| --- | --- | --- | --- | --- | --- | --- |
| A1 | S'inscrire avec l'identifiant « awa » | Compte créé, accès aux onglets | | | | |
| A2 | S'inscrire à nouveau avec « awa » | Refusé : identifiant déjà pris | | | | |
| A3 | Se déconnecter puis se reconnecter | Retour sur ses données | | | | |
| A4 | Modifier son nom et sa description (Profil) | Changement visible et conservé après rechargement | | | | |
| A5 | Rechercher « kofi » dans Personnes | Kofi apparaît | | | | |
| A6 | Ouvrir le profil de Kofi puis « écrire un message » | Une conversation s'ouvre avec Kofi | | | | |
| A7 | Ajouter une photo de profil | Photo affichée à la place de l'initiale | | | | |
| A8 | Supprimer son compte | Compte supprimé ; règles de la décision D4 respectées | | | | |

## Module B — Conversations et messages

| N° | Action | Résultat attendu | Obtenu | Statut | Testeur | Date |
| --- | --- | --- | --- | --- | --- | --- |
| B1 | Awa envoie un message à Kofi | Message visible chez les deux | | | | |
| B2 | Kofi répond en citant le message | La réponse affiche le message cité | | | | |
| B3 | Awa modifie son message | Texte changé, mention « modifié » | | | | |
| B4 | Kofi essaie de modifier un message d'Awa | Refusé | | | | |
| B5 | Awa supprime son message | « Message supprimé » affiché (décision D3) | | | | |
| B6 | Kofi réagit 👍 puis ❤️ au même message | Une seule réaction, la dernière (décision D5) | | | | |
| B7 | Envoyer une photo en pièce jointe | Photo affichée dans la conversation | | | | |
| B8 | Envoyer un message vide sans pièce jointe | Refusé | | | | |
| B9 | Awa épingle la conversation | Épinglée chez Awa, pas chez Kofi | | | | |
| B10 | Awa archive la conversation | Filtre « Archivées » chez Awa seulement | | | | |
| B11 | Kofi reçoit un message non lu | Badge et filtre « Non lues » ; disparaît après lecture | | | | |
| B12 | Rechercher une conversation par nom | Conversation trouvée | | | | |

## Module C — Publications et interactions

| N° | Action | Résultat attendu | Obtenu | Statut | Testeur | Date |
| --- | --- | --- | --- | --- | --- | --- |
| C1 | Publier une légende seule | Publication visible dans le fil | | | | |
| C2 | Publier une vidéo avec légende | Vidéo lue quand elle est visible dans le fil | | | | |
| C3 | Publier sans légende | Refusé | | | | |
| C4 | Modifier la légende de sa publication | Légende changée | | | | |
| C5 | Kofi essaie de modifier la publication d'Awa | Refusé | | | | |
| C6 | Aimer puis aimer à nouveau | Le j'aime est ajouté puis retiré | | | | |
| C7 | Commenter une publication | Commentaire visible, compteur à jour | | | | |
| C8 | Répondre à un commentaire | Réponse rattachée (décision D6) | | | | |
| C9 | Modifier, aimer, supprimer son commentaire | Actions possibles sur ses propres commentaires seulement | | | | |
| C10 | Supprimer sa publication | Publication, commentaires et j'aime supprimés | | | | |
| C11 | Ouvrir « Mes vidéos » | Seulement ses propres publications | | | | |

## Bilan

| Module | Tests | OK | Bugs | Testé par | Date |
| --- | --- | --- | --- | --- | --- |
| A | 8 | | | | |
| B | 12 | | | | |
| C | 11 | | | | |
