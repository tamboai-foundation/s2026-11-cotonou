# CY-M01 — Exercices de protection (F1-17 à F1-21)

| Dossier | Tâche | Sujet | Binôme |
| --- | --- | --- | --- |
| exercice-1 | F1-17 | Inventer une méthode de protection d'un texte alphabétique | Binôme 1 |
| exercice-2 | F1-18 | Une méthode paramétrable (bien plus que 25 possibilités) | Binôme 2 |
| exercice-3 | F1-19 | Protéger tous les caractères (ASCII étendu, 256) | Binôme 3 |
| exercice-4 | F1-20 | Une fonction sur les nombres qui protège un message | Binôme 4 |
| exercice-5 | F1-21 | Protéger les octets, plus qu'une addition de clé | Binôme 5 |

**Règle d'or (tous les exercices)** : deux symboles différents ne donnent jamais le même symbole protégé ; déprotéger redonne exactement le message.

## Lancer les tests
Depuis la racine du dépôt, dans cmd :
```
python -m pytest cy-m01
```
Un seul exercice : `python -m pytest cy-m01/exercice-1`

Au départ, les tests sont **rouges** (fonctions pas encore écrites) : c'est normal. Le binôme écrit sa méthode jusqu'à ce qu'ils passent au **vert**.

Ce dossier ne touche jamais au code de NGoma (`objectif-1-messagerie`).
