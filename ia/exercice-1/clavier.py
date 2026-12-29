"""Exercice 1 IA (F1-22) : le clavier de la messagerie.

Après un mot, il propose les 3 suites les plus probables avec leur fréquence (%).
Il apprend chaque nouveau message sans tout relire depuis le début.
Pôle IA : écrivez les méthodes.
"""


class Clavier:
    def __init__(self):
        self.suites = {}  # exemple : {"je": {"suis": 12, "vais": 5}}

    def apprendre(self, phrase: str) -> None:
        """Ajoute UNE phrase aux comptes (sans relire les précédentes)."""
        raise NotImplementedError("À écrire par le pôle IA")

    def frequences(self, mot: str) -> dict[str, float]:
        """Toutes les suites connues de `mot`, en pourcentage (total = 100)."""
        raise NotImplementedError("À écrire par le pôle IA")

    def propositions(self, mot: str) -> list[tuple[str, float]]:
        """Les 3 suites les plus probables : [(mot, pourcentage), ...]."""
        raise NotImplementedError("À écrire par le pôle IA")


def charger_corpus(chemin: str) -> list[str]:
    with open(chemin, encoding="utf-8") as f:
        return [ligne.strip() for ligne in f if ligne.strip()]
