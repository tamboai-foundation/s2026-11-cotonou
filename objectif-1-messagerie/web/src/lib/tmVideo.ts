// Groupe C — Pont TModeler du module 3 : publications, j'aime et commentaires (remplace VideoBridgeMock).
import { getCore } from './tm'
import { Abonnes, Lecture, ME, demander, ecrire, enregistrerPont, messageErreur, toutRafraichir, type Appel } from './tmCommun'
import type { Post, PostComment, VideoBridge } from './types'

type Cb = Parameters<Appel>[0]

/** Fonctions Kotlin de pont/ExportsVideo.kt (chacune répond par callback). */
type VideoCore = {
  ngomaPosts(auteurId: number, cb: Cb): void
  ngomaPublish(legende: string, nomFichier: string, typeMime: string, cb: Cb): void
  ngomaEditPost(publicationId: number, legende: string, cb: Cb): void
  ngomaRemovePost(publicationId: number, cb: Cb): void
  ngomaToggleLike(publicationId: number, cb: Cb): void
  ngomaComments(publicationId: number, cb: Cb): void
  ngomaAddComment(publicationId: number, texte: string, parentId: number, cb: Cb): void
  ngomaEditComment(commentaireId: number, texte: string, cb: Cb): void
  ngomaRemoveComment(commentaireId: number, cb: Cb): void
  ngomaToggleCommentLike(commentaireId: number, cb: Cb): void
}

/** Publication telle que renvoyée par le core (le média est décrit, pas encore affichable). */
type PublicationLue = Post & { mediaId?: number; mediaKind?: 'image' | 'video'; mediaName?: string }

const core = () => getCore<VideoCore>()

export class VideoBridgeTM implements VideoBridge {
  private abonnes = new Abonnes()
  /**
   * Fichiers choisis pendant cette visite. TModeler enregistre la référence du média (nom, type) ;
   * le stockage du fichier lui-même dans le navigateur est limité (doc Web §18 : 256 Kio), voir T8.
   * Après rechargement, une publication dont le fichier n'est plus disponible s'affiche avec sa légende.
   */
  private fichiers = new Map<number, string>()
  private fil = new Lecture<Post[]>(this.abonnes, [], (liste) => (liste as PublicationLue[]).map((p) => this.versPost(p)))
  private notes = new Lecture<PostComment[]>(this.abonnes, [])

  constructor() {
    enregistrerPont((vider) => {
      this.fil.invalider(vider)
      this.notes.invalider(vider)
      this.abonnes.emit()
    })
  }

  subscribe(listener: () => void) {
    return this.abonnes.subscribe(listener)
  }

  private versPost(p: PublicationLue): Post {
    const url = p.mediaId ? this.fichiers.get(p.mediaId) : undefined
    const { mediaId: _id, mediaKind, mediaName: _nom, ...reste } = p
    return url ? { ...reste, mediaUrl: url, mediaType: mediaKind } : { ...reste, mediaUrl: '', mediaType: undefined }
  }

  posts() {
    return this.fil.lire('0', (cb) => core().ngomaPosts(0, cb))
  }

  userPosts(userId: number) {
    return this.fil.lire(String(userId), (cb) => core().ngomaPosts(userId, cb))
  }

  /** La publication est enregistrée en arrière-plan ; le fil se met à jour dès qu'elle est prête. */
  publish(input: { caption: string; file?: File }): Post {
    demander<PublicationLue>((cb) => core().ngomaPublish(input.caption, input.file?.name ?? '', input.file?.type ?? '', cb))
      .then((lue) => {
        if (input.file && lue.mediaId) this.fichiers.set(lue.mediaId, URL.createObjectURL(input.file))
      })
      .catch((e) => console.warn('NGoma :', messageErreur(e)))
      .finally(() => toutRafraichir())
    return { id: 0, authorId: ME, caption: input.caption.trim(), mediaUrl: '', time: Date.now(), likes: [] }
  }

  editPost(postId: number, caption: string) {
    void ecrire((cb) => core().ngomaEditPost(postId, caption, cb))
  }

  removePost(postId: number) {
    void ecrire((cb) => core().ngomaRemovePost(postId, cb))
  }

  toggleLike(postId: number) {
    void ecrire((cb) => core().ngomaToggleLike(postId, cb))
  }

  comments(postId: number) {
    return this.notes.lire(String(postId), (cb) => core().ngomaComments(postId, cb))
  }

  addComment(postId: number, text: string, parentId?: number) {
    void ecrire((cb) => core().ngomaAddComment(postId, text, parentId ?? 0, cb))
  }

  editComment(commentId: number, text: string) {
    void ecrire((cb) => core().ngomaEditComment(commentId, text, cb))
  }

  removeComment(commentId: number) {
    void ecrire((cb) => core().ngomaRemoveComment(commentId, cb))
  }

  toggleCommentLike(commentId: number) {
    void ecrire((cb) => core().ngomaToggleCommentLike(commentId, cb))
  }
}
