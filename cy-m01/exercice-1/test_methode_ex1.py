from methode_ex1 import ALPHABET, proteger, deproteger

MESSAGES = ["COTONOU", "BONJOUR", "TAMBOAIFOUNDATION", "A", "ZZZ", ""]


def test_aller_retour():
    for m in MESSAGES:
        assert deproteger(proteger(m)) == m


def test_regle_d_or():
    # Les 26 lettres protégées sont toutes différentes : jamais A et B qui donnent X.
    protegees = [proteger(lettre) for lettre in ALPHABET]
    assert len(set(protegees)) == 26


def test_le_texte_change():
    # Une méthode de protection doit vraiment modifier le message.
    assert proteger("COTONOU") != "COTONOU"
