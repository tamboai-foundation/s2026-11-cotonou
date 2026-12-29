"""Exercice 4 CY (F1-20) : une fonction sur les nombres qui protège un message.

Chemin : texte -> nombres -> fonction(paramètres) -> nombres protégés
Retour : nombres protégés -> fonction inverse -> nombres -> texte
Binôme 4 : choisissez votre fonction (autre que les exemples de la séance).
"""

PARAMETRES = None  # À REMPLIR : les paramètres de votre fonction


def texte_vers_nombres(texte: str) -> list[int]:
    return [ord(c) for c in texte]


def nombres_vers_texte(nombres: list[int]) -> str:
    return "".join(chr(n) for n in nombres)


def fonction(x: int, parametres) -> int:
    raise NotImplementedError("À écrire par le binôme 4")


def fonction_inverse(y: int, parametres) -> int:
    raise NotImplementedError("À écrire par le binôme 4")


def proteger(texte: str, parametres) -> list[int]:
    return [fonction(x, parametres) for x in texte_vers_nombres(texte)]


def deproteger(nombres: list[int], parametres) -> str:
    return nombres_vers_texte([fonction_inverse(y, parametres) for y in nombres])
