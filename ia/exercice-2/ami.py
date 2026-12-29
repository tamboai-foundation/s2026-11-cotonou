"""Exercice 2 IA (F1-23) : l'ami qui ne récite pas.

Il apprend sur au moins 200 réponses de l'équipe, puis écrit sa propre
réponse mot après mot, grâce à un hasard contrôlé (la roulette ou autre).
Pôle IA : écrivez les méthodes (à partir du mercredi 30, après l'Insight).
"""

import random

DEBUT, FIN = "<debut>", "<fin>"


class Ami:
    def __init__(self, graine=None):
        self.suites = {}            # même idée que le clavier de l'exercice 1
        self.hasard = random.Random(graine)

    def apprendre(self, reponse: str) -> None:
        raise NotImplementedError("À écrire par le pôle IA")

    def tirer_suivant(self, mot: str) -> str:
        """Tire le mot suivant au hasard, en respectant les proportions apprises."""
        raise NotImplementedError("À écrire par le pôle IA")

    def repondre(self) -> str:
        """Écrit une réponse complète, mot après mot, de DEBUT jusqu'à FIN."""
        raise NotImplementedError("À écrire par le pôle IA")
