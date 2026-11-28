import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Api } from '../../services/api';
import { Auth } from '../../services/auth';
import { CampusEvent } from '../../models/comunidade';

@Component({ selector: 'app-eventos', imports: [FormsModule], templateUrl: './eventos.html', styleUrl: './eventos.css' })
export class Eventos implements OnInit {
  events: CampusEvent[] = [];
  title = ''; description = ''; startsAt = ''; location = ''; rules = '';
  visibility: 'COMMUNITY' | 'PUBLIC' = 'COMMUNITY';
  targetId = ''; reason = 'OTHER'; details = '';
  erro = ''; sucesso = '';
  constructor(public auth: Auth, private api: Api) {}
  ngOnInit(): void { this.carregar(); }
  carregar(): void { this.api.listarEventos().subscribe({ next: (events) => { this.events = events; }, error: () => { this.erro = 'Não foi possível carregar os eventos.'; } }); }
  criar(): void {
    this.api.criarEvento({ title: this.title, description: this.description, startsAt: new Date(this.startsAt).toISOString(), location: this.location, rules: this.rules, visibility: this.visibility }).subscribe({
      next: (event) => { this.events = [event, ...this.events]; this.title = ''; this.description = ''; this.startsAt = ''; this.location = ''; this.rules = ''; this.visibility = 'COMMUNITY'; this.sucesso = 'Evento publicado para a comunidade.'; this.erro = ''; },
      error: (error) => { this.erro = error.status === 401 ? 'Entre na sua conta para publicar um evento.' : 'Não foi possível publicar o evento.'; },
    });
  }
  selecionarDenuncia(event: CampusEvent): void { this.targetId = event.id; this.sucesso = ''; }
  denunciar(): void {
    this.api.denunciar('EVENT', this.targetId, this.reason, this.details).subscribe({
      next: () => { this.sucesso = 'Denúncia registrada para análise humana.'; this.erro = ''; this.targetId = ''; this.details = ''; },
      error: (error) => { this.erro = error.status === 401 ? 'Entre na sua conta para denunciar.' : 'Não foi possível registrar a denúncia.'; },
    });
  }
  formatarData(value: string): string { return new Date(value).toLocaleString('pt-BR', { dateStyle: 'medium', timeStyle: 'short' }); }
}
