// Groupe A — Pont TModeler du module 1 : compte et utilisateurs (remplace AccountBridgeMock).
import { getCore } from './tm'
import { Abonnes, Lecture, ME, demander, ecrire, enregistrerPont, setMe, toutRafraichir, type Appel } from './tmCommun'
import type { AccountBridge, User } from './types'

type Cb = Parameters<Appel>[0]

/** Fonctions Kotlin de pont/ExportsCompte.kt (chacune répond par callback). */
type CompteCore = {
  ngomaSessionUser(cb: Cb): void
  ngomaRegister(nom: string, identifiant: string, cb: Cb): void
  ngomaLogin(identifiant: string, cb: Cb): void
  ngomaLogout(cb: Cb): void
  ngomaUsers(recherche: string, cb: Cb): void
  ngomaUpdateProfile(nom: string, description: string, cb: Cb): void
  ngomaDeleteAccount(cb: Cb): void
}

const core = () => getCore<CompteCore>()

export class AccountBridgeTM implements AccountBridge {
  private abonnes = new Abonnes()
  private listes = new Lecture<User[]>(this.abonnes, [])

  constructor() {
    enregistrerPont((vider) => {
      this.listes.invalider(vider)
      this.abonnes.emit()
    })
  }

  subscribe(listener: () => void) {
    return this.abonnes.subscribe(listener)
  }

  async restoreSession(): Promise<User | null> {
    const u = await demander<User | null>((cb) => core().ngomaSessionUser(cb)).catch(() => null)
    setMe(u?.id ?? 0)
    return u
  }

  // Le mot de passe n'est pas vérifié en module 1 (décision D1).
  // Les erreurs (identifiant pris, compte inconnu…) remontent à l'écran de connexion.
  async login(identifier: string, _password: string): Promise<User> {
    return this.ouvrir(await demander<User>((cb) => core().ngomaLogin(identifier, cb)))
  }

  async register(name: string, identifier: string, _password: string): Promise<User> {
    return this.ouvrir(await demander<User>((cb) => core().ngomaRegister(name, identifier, cb)))
  }

  private ouvrir(u: User): User {
    setMe(u.id)
    toutRafraichir(true)
    return u
  }

  async logout() {
    await demander((cb) => core().ngomaLogout(cb)).catch(() => null)
    setMe(0)
    toutRafraichir(true)
  }

  users(query = '') {
    return this.listes.lire(query, (cb) => core().ngomaUsers(query, cb))
  }

  user(id: number) {
    return this.users().find((u) => u.id === id)
  }

  updateProfile(patch: { name?: string; bio?: string }) {
    const me = this.user(ME)
    if (!me) return
    void ecrire((cb) => core().ngomaUpdateProfile(patch.name ?? me.name, patch.bio ?? me.bio ?? '', cb))
  }

  async deleteAccount() {
    await ecrire((cb) => core().ngomaDeleteAccount(cb))
    setMe(0)
    toutRafraichir(true)
  }
}
