import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Api } from '../../services/api';
import { Auth } from '../../services/auth';
import { ToastService } from '../../services/toast';
import { Playlist } from '../../models/comunidade';

@Component({ selector: 'app-playlists', imports: [FormsModule, RouterLink], templateUrl: './playlists.html', styleUrl: './playlists.css' })
export class Playlists implements OnInit {
  playlists: Playlist[] = [];
  title = '';
  context = 'FOCUS';
  description = '';
  visibility: 'PRIVATE' | 'COMMUNITY' | 'PUBLIC' = 'PRIVATE';
  selected: Playlist | null = null;
  trackTitle = '';
  trackArtist = '';
  provider = '';
  externalUrl = '';
  erro = '';
  sucesso = '';
  carregandoLista = false;

  constructor(
    public auth: Auth,
    private api: Api,
    private cdr: ChangeDetectorRef,
    private toast: ToastService,
    private router: Router,
  ) {}
  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregandoLista = true;
    this.api.listarPlaylists().pipe(
      finalize(() => {
        this.carregandoLista = false;
        this.cdr.detectChanges();
      }),
    ).subscribe({
      next: (items) => { this.playlists = items; },
      error: () => { this.erro = 'Não foi possível carregar as playlists.'; },
    });
  }

  rotuloContexto(ctx: string): string {
    const map: Record<string, string> = {
      FOCUS: 'Foco', READING: 'Leitura', REVIEW: 'Revisão', BREAK: 'Intervalo', EVENT: 'Evento',
    };
    return map[ctx] ?? ctx;
  }

  rotuloVisibilidade(v: string): string {
    const map: Record<string, string> = {
      PRIVATE: 'Privada', COMMUNITY: 'Comunidade', PUBLIC: 'Pública',
    };
    return map[v] ?? v;
  }

  focarCriacao(): void {
    if (!this.auth.user()) {
      void this.router.navigate(['/entrar'], { queryParams: { returnUrl: '/playlists#form-criar-playlist' } });
      return;
    }
    this.rolarEFocar('form-criar-playlist', 'input-titulo-playlist');
  }

  criar(): void {
    this.erro = '';
    this.sucesso = '';
    this.api.criarPlaylist({ title: this.title, context: this.context, description: this.description, visibility: this.visibility }).subscribe({
      next: (playlist) => {
        this.playlists = [playlist, ...this.playlists];
        this.title = '';
        this.description = '';
        this.toast.sucesso('Playlist criada. Adicione faixas apenas por links externos HTTPS.');
      },
      error: (error) => {
        const mensagem = error.status === 401
          ? 'Entre na sua conta para criar uma playlist.'
          : 'Não foi possível criar a playlist.';
        this.erro = mensagem;
        this.toast.erro(mensagem);
      },
    });
  }

  selecionar(playlist: Playlist): void { this.selected = playlist; this.erro = ''; this.sucesso = ''; }
  adicionarFaixa(): void {
    if (!this.selected) return;
    this.api.adicionarFaixa(this.selected.id, { title: this.trackTitle, artist: this.trackArtist, provider: this.provider, externalUrl: this.externalUrl }).subscribe({
      next: (updated) => { this.playlists = this.playlists.map((item) => item.id === updated.id ? updated : item); this.selected = updated; this.trackTitle = ''; this.trackArtist = ''; this.provider = ''; this.externalUrl = ''; this.sucesso = 'Link externo adicionado.'; },
      error: (error) => { this.erro = error.status === 400 ? 'Use um link externo HTTPS válido.' : (error.status === 401 ? 'Entre na sua conta para editar a playlist.' : 'Não foi possível adicionar o link.'); },
    });
  }

  private rolarEFocar(formId: string, inputId: string): void {
    const form = document.getElementById(formId);
    const input = document.getElementById(inputId) as HTMLInputElement | null;
    const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    form?.scrollIntoView({ behavior: reduced ? 'auto' : 'smooth', block: 'start' });
    input?.focus();
  }
}
