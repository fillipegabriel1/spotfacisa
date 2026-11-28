import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Api } from '../../services/api';
import { Auth } from '../../services/auth';
import { StudySession } from '../../models/comunidade';

@Component({ selector: 'app-sessoes', imports: [FormsModule, RouterLink], templateUrl: './sessoes.html', styleUrl: './sessoes.css' })
export class Sessoes implements OnInit {
  sessions: StudySession[] = [];
  title = '';
  description = '';
  startsAt = '';
  durationMinutes = 60;
  modality: 'IN_PERSON' | 'ONLINE' = 'IN_PERSON';
  locationOrLink = '';
  capacity = 5;
  erro = '';
  sucesso = '';
  carregando = false;

  constructor(public auth: Auth, private api: Api) {}
  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.api.listarStudySessions().subscribe({
      next: (sessions) => { this.sessions = sessions; this.erro = ''; },
      error: () => { this.erro = 'Entre na sua conta para consultar as sessões abertas.'; },
    });
  }

  criar(): void {
    this.erro = ''; this.sucesso = ''; this.carregando = true;
    this.api.criarStudySession({
      title: this.title, description: this.description,
      startsAt: new Date(this.startsAt).toISOString(), durationMinutes: this.durationMinutes,
      modality: this.modality, locationOrLink: this.locationOrLink, capacity: this.capacity,
    }).subscribe({
      next: (session) => { this.sessions = [session, ...this.sessions]; this.sucesso = 'Sessão criada.'; this.title = ''; this.description = ''; this.startsAt = ''; this.locationOrLink = ''; this.carregando = false; },
      error: (error) => { this.erro = error.status === 401 ? 'Entre na sua conta para criar uma sessão.' : 'Não foi possível criar a sessão. Confira os campos e tente novamente.'; this.carregando = false; },
    });
  }

  participar(session: StudySession): void {
    this.api.participarStudySession(session.id).subscribe({
      next: (updated) => { this.atualizar(updated); this.sucesso = 'Participação confirmada.'; this.erro = ''; },
      error: (error) => { this.erro = error.status === 401 ? 'Entre na sua conta para participar.' : (error.error?.detail ?? 'Não foi possível participar desta sessão.'); },
    });
  }

  sair(session: StudySession): void {
    this.api.sairStudySession(session.id).subscribe({
      next: (updated) => { this.atualizar(updated); this.sucesso = 'Você saiu da sessão e a vaga foi liberada.'; this.erro = ''; },
      error: () => { this.erro = 'Não foi possível cancelar sua participação.'; },
    });
  }

  cancelar(session: StudySession): void {
    this.api.cancelarStudySession(session.id).subscribe({
      next: () => { this.sessions = this.sessions.filter((item) => item.id !== session.id); this.sucesso = 'Sessão cancelada.'; this.erro = ''; },
      error: () => { this.erro = 'Não foi possível cancelar a sessão.'; },
    });
  }

  private atualizar(updated: StudySession): void { this.sessions = this.sessions.map((session) => session.id === updated.id ? updated : session); }
  formatarData(value: string): string { return new Date(value).toLocaleString('pt-BR', { dateStyle: 'medium', timeStyle: 'short' }); }
}
