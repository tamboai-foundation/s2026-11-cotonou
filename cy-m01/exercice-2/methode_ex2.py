"""Exercice 2 CY (F1-18) : une méthode paramétrable.

La méthode reste fixe ; la clé la fait varier.
Binôme 2 : choisissez la forme de votre clé (mot, liste de nombres...),
mettez deux exemples de clés dans CLE_A et CLE_B, et écrivez les fonctions.
"""

ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

CLE_A = None  # À REMPLIR : un exemple de clé
CLE_B = None  # À REMPLIR : une autre clé


def proteger(texte: str, cle) -> str:
    raise NotImplementedError("À écrire par le binôme 2")


def deproteger(texte_protege: str, cle) -> str:
    raise NotImplementedError("À écrire par le binôme 2")


def nombre_de_cles() -> int:
    """Combien de clés différentes notre méthode accepte (bien plus que 25)."""
    raise NotImplementedError("À écrire par le binôme 2")
