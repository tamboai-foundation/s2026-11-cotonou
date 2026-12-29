from collections import Counter

from ami import Ami

REPONSES = [
    "on dit quoi",
    "on est là",
    "ça va un peu",
    "ça va bien merci",
    "on est là hein",
    "ça va et toi",
]


def ami_entraine(graine=1):
    a = Ami(graine)
    for r in REPONSES:
        a.apprendre(r)
    return a


def test_les_reponses_varient():
    a = ami_entraine()
    assert len({a.repondre() for _ in range(10)}) > 1


def test_proportions_sur_10000_tirages():
    # Après « on » : « dit » 1 fois, « est » 2 fois -> environ 33 % / 67 %.
    a = ami_entraine()
    tirages = Counter(a.tirer_suivant("on") for _ in range(10_000))
    assert abs(tirages["est"] / 10_000 - 2 / 3) < 0.03
    assert abs(tirages["dit"] / 10_000 - 1 / 3) < 0.03


def test_deux_mots_jamais_vus_a_la_suite_ne_se_suivent_jamais():
    a = ami_entraine()
    paires_connues = set()
    for r in REPONSES:
        mots = r.split()
        paires_connues |= set(zip(mots, mots[1:]))
    for _ in range(500):
        mots = a.repondre().split()
        for paire in zip(mots, mots[1:]):
            assert paire in paires_connues
