// Groupe B — Pont TModeler du module 2 : conversations et messages (remplace MessagingBridgeMock).
import { getCore } from './tm'
import { Abonnes, Lecture, demander, ecrire, enregistrerPont, toutRafraichir, type Appel } from './tmCommun'
import type { Conversation, Message, MessagingBridge } from './types'

type Cb = Parameters<Appel>[0]

/** Fonctions Kotlin de pont/ExportsMessagerie.kt (chacune répond par callback). */
type MessagerieCore = {
  ngomaConversations(cb: Cb): void
  ngomaMessages(conversationId: number, cb: Cb): void
  ngomaSend(conversationId: number, texte: string, reponseAId: number, pieceJointe: string, cb: Cb): void
  ngomaEditMessage(messageId: number, texte: string, cb: Cb): void
  ngomaRemoveMessage(messageId: number, cb: Cb): void
  ngomaReact(messageId: number, emoji: string, cb: Cb): void
  ngomaMarkRead(conversationId: number, cb: Cb): void
  ngomaSetOption(conversationId: number, option: string, valeur: boolean, cb: Cb): void
  ngomaCreateConversation(titre: string, cb: Cb): void
}

type ConversationLue = Conversation & { last?: Message }

const core = () => getCore<MessagerieCore>()

export class MessagingBridgeTM implements MessagingBridge {
  private abonnes = new Abonnes()
  private convs = new Lecture<ConversationLue[]>(this.abonnes, [])
  private msgs = new Lecture<Message[]>(this.abonnes, [])
  private lectureEnCours = new Set<number>()

  constructor() {
    enregistrerPont((vider) => {
      this.convs.invalider(vider)
      this.msgs.invalider(vider)
      this.abonnes.emit()
    })
  }

  subscribe(listener: () => void) {
    return this.abonnes.subscribe(listener)
  }

  conversations(): Conversation[] {
    return this.convs.lire('', (cb) => core().ngomaConversations(cb))
  }

  messages(conversationId: number) {
    return this.msgs.lire(String(conversationId), (cb) => core().ngomaMessages(conversationId, cb))
  }

  lastMessage(conversationId: number) {
    return (this.conversations() as ConversationLue[]).find((c) => c.id === conversationId)?.last
  }

  send(conversationId: number, text: string, opts?: { replyToId?: number; attachment?: string }) {
    void ecrire((cb) => core().ngomaSend(conversationId, text, opts?.replyToId ?? 0, opts?.attachment ?? '', cb))
  }

  edit(messageId: number, text: string) {
    void ecrire((cb) => core().ngomaEditMessage(messageId, text, cb))
  }

  remove(messageId: number) {
    void ecrire((cb) => core().ngomaRemoveMessage(messageId, cb))
  }

  react(messageId: number, emoji: string) {
    void ecrire((cb) => core().ngomaReact(messageId, emoji, cb))
  }

  markRead(conversationId: number) {
    // Rien à faire s'il n'y a pas de non lus, ou si le marquage est déjà en cours.
    if (!this.conversations().find((c) => c.id === conversationId)?.unread) return
    if (this.lectureEnCours.has(conversationId)) return
    this.lectureEnCours.add(conversationId)
    void ecrire((cb) => core().ngomaMarkRead(conversationId, cb)).finally(() => this.lectureEnCours.delete(conversationId))
  }

  setPinned(conversationId: number, value: boolean) {
    void ecrire((cb) => core().ngomaSetOption(conversationId, 'pinned', value, cb))
  }

  setMuted(conversationId: number, value: boolean) {
    void ecrire((cb) => core().ngomaSetOption(conversationId, 'muted', value, cb))
  }

  setArchived(conversationId: number, value: boolean) {
    void ecrire((cb) => core().ngomaSetOption(conversationId, 'archived', value, cb))
  }

  /**
   * Conversation déjà connue : son id tout de suite. Sinon elle est créée en arrière-plan et on renvoie 0 :
   * l'écran l'ouvre dès qu'elle apparaît dans la liste (voir Home.tsx).
   */
  createConversation(title: string) {
    const existante = this.conversations().find((c) => c.title === title)
    if (existante) return existante.id
    demander<{ id: number }>((cb) => core().ngomaCreateConversation(title, cb))
      .catch((e) => console.warn('NGoma :', e))
      .finally(() => toutRafraichir())
    return 0
  }
}
