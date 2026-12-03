// Chargement du core Kotlin/Wasm (TModeler).
// Le core est construit par `npm run core:build` puis copié par `npm run sync:core` dans src/core.
// Sans lui, l'interface fonctionne quand même avec les mocks (voir bridge.ts).
import { DB_NAME } from './config'

type NGomaCore = {
  ngomaInit(dbName: string): boolean
  ngomaCreateNote(title: string, content: string): number
  ngomaNoteCount(cb: (n: number) => void): void
}

let core: NGomaCore | null = null

export async function startTModeler(): Promise<boolean> {
  try {
    // Présent seulement après npm run sync:core : sans lui, aucune erreur, l'interface reste sur les mocks
    const load = Object.values(import.meta.glob<{ default?: unknown }>('../core/ngoma-core-web-wasm-js.mjs'))[0]
    if (!load) return false
    const mod = await load()
    const c = (mod.default ?? mod) as NGomaCore
    if (!c.ngomaInit(DB_NAME)) return false
    core = c
    return true
  } catch {
    return false
  }
}

/** true quand le core TModeler est chargé : les ponts TModeler remplacent alors les mocks. */
export function hasCore(): boolean {
  return core !== null
}

/** Le core, vu avec les fonctions d'un module (chaque fichier tmXxx.ts déclare les siennes). */
export function getCore<T>(): T {
  if (!core) throw new Error('NOT_READY')
  return core as unknown as T
}

export function noteCount(): Promise<number | null> {
  const c = core
  if (!c) return Promise.resolve(null)
  return new Promise((resolve) => c.ngomaNoteCount(resolve))
}

export function createNote(title: string, content: string): boolean {
  if (!core) return false
  core.ngomaCreateNote(title, content)
  return true
}
