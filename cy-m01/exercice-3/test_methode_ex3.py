from methode_ex3 import CLE_A, CLE_B, proteger, deproteger, nombre_de_cles

TOUS = "".join(chr(i) for i in range(256))
MESSAGES = ["Bonjour Cotonou !", "Prix : 25 000 FCFA, ça va ?", "é è à ç ù", TOUS, ""]


def test_aller_retour():
    for cle in (CLE_A, CLE_B):
        for m in MESSAGES:
            assert deproteger(proteger(m, cle), cle) == m


def test_reste_dans_les_256_caracteres():
    for c in proteger(TOUS, CLE_A):
        assert 0 <= ord(c) <= 255


def test_regle_d_or():
    for cle in (CLE_A, CLE_B):
        protegees = [proteger(chr(i), cle) for i in range(256)]
        assert len(set(protegees)) == 256


def test_la_cle_change_le_resultat():
    assert proteger("Bonjour Cotonou !", CLE_A) != proteger("Bonjour Cotonou !", CLE_B)


def test_quantite_enorme_de_cles():
    assert nombre_de_cles() > 10 ** 9
