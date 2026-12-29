from clavier import Clavier

PHRASES = [
    "je suis en route",
    "je suis à la maison",
    "je vais bien",
    "on se voit à quelle heure",
    "je suis là",
]


def clavier_entraine():
    c = Clavier()
    for p in PHRASES:
        c.apprendre(p)
    return c


def test_les_frequences_font_100():
    c = clavier_entraine()
    assert abs(sum(c.frequences("je").values()) - 100) < 1e-9


def test_au_plus_trois_propositions_triees():
    c = clavier_entraine()
    props = c.propositions("je")
    assert 1 <= len(props) <= 3
    assert props[0][0] == "suis"
    assert [f for _, f in props] == sorted((f for _, f in props), reverse=True)


def test_mot_jamais_vu_ne_plante_pas():
    c = clavier_entraine()
    assert c.propositions("ndolé") == []


def test_un_nouveau_message_change_les_propositions():
    c = clavier_entraine()
    avant = c.propositions("on")
    c.apprendre("on dit quoi")
    assert c.propositions("on") != avant
