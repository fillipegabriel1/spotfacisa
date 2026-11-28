import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../../services/api';
import { Auth } from '../../services/auth';
import { Playlist } from '../../models/comunidade';

@Component({ selector: 'app-playlists', imports: [FormsModule], templateUrl: './playlists.html', styleUrl: './playlists.css' })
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

  constructor(public auth: Auth, private api: Api) {}
  ngOnInit(): void { this.carregar(); }
  carregar(): void { this.api.listarPlaylists().subscribe({ next: (items) => { this.playlists = items; }, error: () => { this.erro = 'Não foi possível carregar as playlists.'; } }); }

  criar(): void {
    this.erro = '';
    this.api.criarPlaylist({ title: this.title, context: this.context, description: this.description, visibility: this.visibility }).subscribe({
      next: (playlist) => { this.playlists = [playlist, ...this.playlists]; this.title = ''; this.description = ''; this.sucesso = 'Playlist criada. Adicione faixas apenas por links externos HTTPS.'; },
      error: (error) => { this.erro = error.status === 401 ? 'Entre na sua conta para criar uma playlist.' : 'Não foi possível criar a playlist.'; },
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
}
