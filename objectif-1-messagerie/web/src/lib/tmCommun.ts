// Outils communs aux trois ponts TModeler (groupe A, PR 1).
//
// Le core Kotlin travaille dans TGate.data (règle Foundation) : chaque fonction reçoit un callback `cb`
// qui reçoit la réponse JSON plus tard. Les écrans, eux, lisent de façon synchrone : chaque pont garde
// donc un cache (Lecture), le remplit en arrière-plan et prévient les écrans quand la donnée arrive.

/** Identifiant de l'utilisateur connecté. Les écrans lisent ME à chaque affichage (liaison ES « vivante »). */
export let ME = 1
export function setMe(id: number) {
  ME = id
}

/** Fonction du core qui répond par callback. */
export type Appel = (cb: (json: string) => void) => void

/** Lit la réponse JSON du core ; une erreur {"error":"CODE"} devient une exception portant ce code. */
export function parse<T>(json: string): T {
  const value = JSON.parse(json)
  if (value && !Array.isArray(value) && typeof value.error === 'string') throw new Error(value.error)
  return value as T
}

/** Appelle le core et attend sa réponse (15 s au plus). */
export function demander<T>(appel: Appel): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const minuteur = setTimeout(() => reject(new Error('DELAI_DEPASSE')), 15000)
    try {
      appel((json) => {
        clearTimeout(minuteur)
        try {
          resolve(parse<T>(json))
        } catch (e) {
          reject(e)
        }
      })
    } catch (e) {
      clearTimeout(minuteur)
      reject(e)
    }
  })
}

/** Messages affichés pour les codes d'erreur du core. */
const MESSAGES: Record<string, string> = {
  IDENTIFIANT_VIDE: 'Saisissez votre téléphone ou votre e-mail.',
  IDENTIFIANT_INVALIDE: 'Identifiant : lettres, chiffres et @ . + - _ seulement, sans espace.',
  IDENTIFIANT_PRIS: 'Cet identifiant est déjà utilisé.',
  COMPTE_INCONNU: 'Aucun compte avec cet identifiant.',
  NON_CONNECTE: 'Vous n’êtes pas connecté.',
  NOT_READY: 'Le moteur TModeler n’est pas chargé.',
  DELAI_DEPASSE: 'Le moteur TModeler ne répond pas.',
}

export function messageErreur(e: unknown): string {
  const code = e instanceof Error ? e.message : String(e)
  return MESSAGES[code] ?? `Une erreur est survenue (${code}).`
}

// ---------- Rafraîchissement ----------
// Après chaque écriture, tous les ponts relisent leurs données et préviennent les écrans :
// un changement de nom (module A) se voit aussi dans le fil (module C), etc.
// Changement d'utilisateur (connexion, déconnexion) : les caches sont vidés.

const ponts = new Set<(vider: boolean) => void>()

export function enregistrerPont(invalider: (vider: boolean) => void) {
  ponts.add(invalider)
}

export function toutRafraichir(vider = false) {
  ponts.forEach((invalider) => invalider(vider))
}

/** Écriture : refus affiché dans la console, puis rafraîchissement de tous les écrans. */
export function ecrire(appel: Appel): Promise<boolean> {
  return demander<unknown>(appel)
    .then(
      () => true,
      (e) => {
        console.warn('NGoma :', messageErreur(e))
        return false
      },
    )
    .finally(() => toutRafraichir())
}

/** Abonnements des écrans (useBridge). */
export class Abonnes {
  private listeners = new Set<() => void>()
  subscribe(listener: () => void) {
    this.listeners.add(listener)
    return () => {
      this.listeners.delete(listener)
    }
  }
  emit() {
    this.listeners.forEach((l) => l())
  }
}

/**
 * Cache de lectures, une entrée par clé (ex. l'id d'une conversation).
 * lire() renvoie tout de suite la dernière valeur connue et lance un chargement si elle n'est plus à jour ;
 * quand la réponse arrive, les écrans sont prévenus et relisent.
 */
export class Lecture<T> {
  private valeurs = new Map<string, T>()
  private aJour = new Set<string>()
  private enCours = new Set<string>()
  private generation = 0

  constructor(
    private abonnes: Abonnes,
    private parDefaut: T,
    private transformer: (brut: T) => T = (brut) => brut,
  ) {}

  lire(cle: string, appel: Appel): T {
    if (!this.aJour.has(cle) && !this.enCours.has(cle)) {
      const gen = this.generation
      this.enCours.add(cle)
      demander<T>(appel)
        .then(
          (v) => {
            if (gen === this.generation) this.valeurs.set(cle, this.transformer(v))
          },
          (e) => console.warn('NGoma :', messageErreur(e)),
        )
        .finally(() => {
          this.enCours.delete(cle)
          if (gen === this.generation) this.aJour.add(cle)
          this.abonnes.emit()
        })
    }
    return this.valeurs.get(cle) ?? this.parDefaut
  }

  /** Les valeurs restent affichées, mais seront relues ; vider = oublier aussi les valeurs. */
  invalider(vider: boolean) {
    this.generation++
    this.aJour.clear()
    if (vider) this.valeurs.clear()
  }
}
