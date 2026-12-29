from methode_ex4 import PARAMETRES, fonction, fonction_inverse, proteger, deproteger

MESSAGES = ["Bonjour Cotonou !", "COTONOU", "ça va ?", ""]


def test_aller_retour():
    for m in MESSAGES:
        assert deproteger(proteger(m, PARAMETRES), PARAMETRES) == m


def test_fonction_reversible_sur_0_a_255():
    for x in range(256):
        assert fonction_inverse(fonction(x, PARAMETRES), PARAMETRES) == x


def test_regle_d_or():
    images = [fonction(x, PARAMETRES) for x in range(256)]
    assert len(set(images)) == 256


def test_le_message_est_transforme():
    m = "COTONOU"
    assert proteger(m, PARAMETRES) != [ord(c) for c in m]
