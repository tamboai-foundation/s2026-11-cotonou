import { AccountBridgeMock, MessagingBridgeMock, VideoBridgeMock } from './mock'
import { hasCore } from './tm'
import type { AccountBridge, MessagingBridge, VideoBridge } from './types'

// Point de bascule mock -> TModeler (F1-16).
// Quand le core Kotlin/Wasm est chargé (npm run core:build puis sync:core), chaque écran utilise le pont
// TModeler ; sinon il garde le mock. Les écrans n'ont rien à changer.
function choisir<T extends object>(tmodeler: T, mock: T): T {
  return new Proxy(mock, {
    get(_cible, nom) {
      const impl = (hasCore() ? tmodeler : mock) as Record<PropertyKey, unknown>
      const valeur = impl[nom]
      return typeof valeur === 'function' ? (valeur as (...args: unknown[]) => unknown).bind(impl) : valeur
    },
  })
}

// --- Groupe A : compte et utilisateurs ---
import { AccountBridgeTM } from './tmCompte'
export const accountBridge: AccountBridge = choisir<AccountBridge>(new AccountBridgeTM(), new AccountBridgeMock())

// --- Groupe B : conversations et messages ---
import { MessagingBridgeTM } from './tmMessagerie'
export const messagingBridge: MessagingBridge = choisir<MessagingBridge>(new MessagingBridgeTM(), new MessagingBridgeMock())

// --- Groupe C : publications et commentaires ---
import { VideoBridgeTM } from './tmVideo'
export const videoBridge: VideoBridge = choisir<VideoBridge>(new VideoBridgeTM(), new VideoBridgeMock())

export * from './types'
// ME : l'utilisateur connecté (1 avec les mocks, l'identifiant TModeler sinon).
export { ME } from './tmCommun'
