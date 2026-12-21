# Fiche de tests — F1-16 (connexion des modèles aux écrans) / 2026

Chaque groupe teste **le module d'un autre groupe** (tests croisés) avec deux comptes, par exemple « awa » et « kofi ».
Remplir les colonnes « Obtenu » et « Statut » (OK / Bug) ; un bug = une ligne dans incidents.md ou une correction dans une PR.

**État au 08/12/2026** : tests faits par les auteurs des PR #20, #22 et #23. Les lignes vides sont à faire pendant l'atelier de tests croisés (chaque groupe teste le module d'un autre).

Testeurs : module A testé par le groupe C · module B testé par le groupe A · module C testé par le groupe B.

## Module A — Utilisateurs

| N° | Action | Résultat attendu | Obtenu | Statut | Testeur | Date |
| --- | --- | --- | --- | --- | --- | --- |
| A1 | S'inscrire avec l'identifiant « awa » | Compte créé, accès aux onglets | Compte créé | OK | Mamadou HAIDARA | 03/12/2026 |
| A2 | S'inscrire à nouveau avec « awa » | Refusé : identifiant déjà pris | « Cet identifiant est déjà utilisé. » | OK | Mamadou HAIDARA | 03/12/2026 |
| A3 | Se déconnecter puis se reconnecter | Retour sur ses données | Session conservée ; « Aucun compte » pour un identifiant inconnu | OK | Mamadou HAIDARA | 03/12/2026 |
| A4 | Modifier son nom et sa description (Profil) | Changement visible et conservé après rechargement | Conservé après F5 | OK | Mamadou HAIDARA | 03/12/2026 |
| A5 | Rechercher « kofi » dans Personnes | Kofi apparaît | Comptes de test listés, recherche filtrée | OK | Mamadou HAIDARA | 03/12/2026 |
| A6 | Ouvrir le profil de Kofi puis « écrire un message » | Une conversation s'ouvre avec Kofi | Conversation Kofi ↔ Awa ouverte depuis Personnes | OK | Orlando | 07/12/2026 |
| A7 | Ajouter une photo de profil | Hors périmètre : l'écran Profil n'a pas de champ photo | N/A | N/A | — | — |
| A8 | Supprimer son compte | Compte supprimé ; règles de la décision D4 respectées | Compte supprimé | OK | Mamadou Haidara | 09/12/2026 |

## Module B — Conversations et messages


| N° | Action | Résultat attendu | Obtenu | Statut | Testeur | Date |
| :--- | :--- | :--- | :--- | :---: | :--- | :---: |
| B1 | Awa envoie un message à Kofi | Message visible chez les deux | Message de Kofi visible chez Awa | OK | Orlando | 08/12/2026 |
| B2 | Kofi répond en citant le message | La réponse affiche le message cité | Conforme à l'attendu | OK | Ezechiel | 09/12/2026 |
| B3 | Awa modifie son message | Texte changé, mention « modifié » | « modifié » affiché | OK | Orlando | 07/12/2026 |
| B4 | Kofi essaie de modifier un message d'Awa | Refusé | Modification refusée | OK | Ezechiel | 09/12/2026 |
| B5 | Awa supprime son message | « Message supprimé » affiché (décision D3) | « Message supprimé » affiché chez Kofi et Awa | OK | Orlando | 08/12/2026 |
| B6 | Kofi réagit 👍 puis ❤️ au même message | Une seule réaction, la dernière (décision D5) | Conforme à l'attendu | OK | Ezechiel | 09/12/2026 |
| B7 | Envoyer un fichier en pièce jointe | « 📎 nom du fichier » affiché (décision D7) | Conforme à l'attendu | OK | Ezechiel | 09/12/2026 |
| B8 | Envoyer un message vide sans pièce jointe | Refusé | Envoi refusé | OK | Ezechiel | 09/12/2026 |
| B9 | Awa épingle la conversation | Épinglée chez Awa, pas chez Kofi | Conforme à l'attendu | OK | Ezechiel | 09/12/2026 |
| B10 | Awa archive la conversation | Filtre « Archivées » chez Awa seulement | Conforme à l'attendu | OK | Ezechiel | 09/12/2026 |
| B11 | Kofi reçoit un message non lu | Badge et filtre « Non lues » ; disparaît après lecture | Badge 1 chez Awa, dernier message affiché (après correctif I14) | OK | Orlando | 08/12/2026 |
| B12 | Rechercher une conversation par nom | Conversation trouvée | Conforme à l'attendu | OK | Ezechiel | 09/12/2026 |

## Module C — Publications et interactions

| N° | Action | Résultat attendu | Obtenu | Statut | Testeur | Date |
| --- | --- | --- | --- | --- | --- | --- |
| C1 | Publier une légende seule | Publication visible dans le fil | Publication visible dans le fil | OK | Orlando | 08/12/2026 |
| C2 | Publier une vidéo avec légende | Vidéo lue quand elle est visible dans le fil | Vidéo avec légende  | OK  |stephane_AMAVI | 09/12/2026 |
| C3 | Publier sans légende ni média | Refusé (bouton « Publier » grisé) | Impossible de publier sans media et sans Légende | OK | stephane_AMAVI et Mamadou Haidara | 09 - 10/12 |
| C4 | Modifier la légende de sa publication | Légende changée | Légende changée, « modifié » affiché | OK | Orlando | 08/12/2026 |
| C5 | Kofi essaie de modifier la publication d'Awa | Refusé | Menu ⋮ absent chez Awa | OK | Orlando | 08/12/2026 |
| C6 | Aimer puis aimer à nouveau | Le j'aime est ajouté puis retiré | Compteur 1 (Kofi) puis 2 (Awa) | OK | Orlando | 08/12/2026 |
| C7 | Commenter une publication | Commentaire visible, compteur à jour | Compteur de commentaires à 1 | OK | Orlando | 08/12/2026 |
| C8 | Répondre à un commentaire | Réponse rattachée (décision D6) | réponse donnée sur commentaire | OK  |stephane_AMAVI | 09/12/2026 |
| C9 | Modifier, aimer, supprimer son commentaire | Actions possibles sur ses propres commentaires seulement | C'est possible de modifier son propre commentaire sur sa vidéo, de mettre un J'aime et de le supprimer. Impossible de modifier le commentaire d'un autre | OK | stephane_AMAVI et Mamadou Haidara | 09 - 10/12 |
| C10 | Supprimer sa publication | Publication, commentaires et j'aime supprimés | Fil vide après suppression | OK | Orlando | 08/12/2026 |
| C11 | Ouvrir « Mes vidéos » | Seulement ses propres publications | ouverture de mes vidéos | OK  |stephane_AMAVI | 09/12/2026 |

## Bilan

| Module | Tests | OK | Bugs | Testé par | Date |
| --- | --- | --- | --- | --- | --- |
| A | 8 | 7 (+1 N/A) | 0 | Mamadou, Orlando | 03 - 07 - 09/12 |
| B | 12 | 12 | 0 (I14 corrigé) | Orlando , Ezéchiel| 07 – 08 - 09/12 |
| C | 11 | 11 | 0 | Orlando, stephane_AMAVI | 08 - 09/12 |
