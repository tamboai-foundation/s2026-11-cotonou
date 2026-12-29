from methode_ex2 import ALPHABET, CLE_A, CLE_B, proteger, deproteger, nombre_de_cles

MESSAGES = ["COTONOU", "BONJOUR", "TAMBOAIFOUNDATION", "A", ""]


def test_aller_retour():
    for cle in (CLE_A, CLE_B):
        for m in MESSAGES:
            assert deproteger(proteger(m, cle), cle) == m


def test_regle_d_or():
    for cle in (CLE_A, CLE_B):
        protegees = [proteger(lettre, cle) for lettre in ALPHABET]
        assert len(set(protegees)) == 26


def test_la_cle_change_le_resultat():
    assert proteger("COTONOU", CLE_A) != proteger("COTONOU", CLE_B)


def test_bien_plus_que_25_cles():
    assert nombre_de_cles() > 25 * 1000
