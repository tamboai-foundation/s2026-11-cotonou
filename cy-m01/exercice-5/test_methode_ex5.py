import os

from methode_ex5 import CLE_A, CLE_B, proteger, deproteger

MESSAGES = [b"Bonjour Cotonou !", bytes(range(256)), os.urandom(1000), b""]


def test_aller_retour():
    for cle in (CLE_A, CLE_B):
        for m in MESSAGES:
            assert deproteger(proteger(m, cle), cle) == m


def test_meme_longueur_et_octets_valides():
    m = bytes(range(256))
    p = proteger(m, CLE_A)
    assert isinstance(p, bytes) and len(p) == len(m)


def test_la_cle_change_le_resultat():
    m = b"Bonjour Cotonou !"
    assert proteger(m, CLE_A) != proteger(m, CLE_B)


def test_le_message_est_transforme():
    m = b"Bonjour Cotonou !"
    assert proteger(m, CLE_A) != m
