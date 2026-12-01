import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Api } from '../../services/api';
import { Auth } from '../../services/auth';
import { ToastService } from '../../services/toast';
import { StudySession } from '../../models/comunidade';

@Component({ selector: 'app-sessoes', imports: [FormsModule, RouterLink], templateUrl: './sessoes.html', styleUrl: './sessoes.css' })
export class Sessoes implements OnInit {
  sessions = signal<StudySession[]>([]);
  title = signal('');
  description = signal('');
  startsAt = signal('');
  durationMinutes = signal(60);
  modality = signal<'IN_PERSON' | 'ONLINE'>('IN_PERSON');
  locationOrLink = signal('');
  capacity = signal(5);
  erro = signal('');
  sucesso = signal('');
  carregando = signal(false);
  carregandoLista = signal(false);

  constructor(
    public auth: Auth,
    private api: Api,
    private toast: ToastService,
    private router: Router,
  ) {}
  ngOnInit(): void { this.carregar(); }

  carregar(): void {
    this.carregandoLista.set(true);
    this.api.listarStudySessions().pipe(
      finalize(() => this.carregandoLista.set(false)),
    ).subscribe({
      next: (sessions) => { this.sessions.set(sessions); this.erro.set(''); },
      error: () => { this.erro.set('Entre na sua conta para consultar as sessões abertas.'); },
    });
  }

  focarCriacao(): void {
    if (!this.auth.user()) {
      void this.router.navigate(['/entrar'], { queryParams: { returnUrl: '/sessoes#form-criar-sessao' } });
      return;
    }
    this.rolarEFocar('form-criar-sessao', 'input-titulo-sessao');
  }

  criar(): void {
    this.erro.set('');
    this.sucesso.set('');
    this.carregando.set(true);
    this.api.criarStudySession({
      title: this.title(), description: this.description(),
      startsAt: new Date(this.startsAt()).toISOString(), durationMinutes: this.durationMinutes(),
      modality: this.modality(), locationOrLink: this.locationOrLink(), capacity: this.capacity(),
    }).subscribe({
      next: (session) => {
        this.sessions.update((list) => [session, ...list]);
        this.title.set('');
        this.description.set('');
        this.startsAt.set('');
        this.locationOrLink.set('');
        this.carregando.set(false);
        this.toast.sucesso('Sessão criada.');
      },
      error: (error) => {
        const mensagem = error.status === 401
          ? 'Entre na sua conta para criar uma sessão.'
          : 'Não foi possível criar a sessão. Confira os campos e tente novamente.';
        this.erro.set(mensagem);
        this.toast.erro(mensagem);
        this.carregando.set(false);
      },
    });
  }

  participar(session: StudySession): void {
    this.api.participarStudySession(session.id).subscribe({
      next: (updated) => { this.atualizar(updated); this.sucesso.set('Participação confirmada.'); this.erro.set(''); },
      error: (error) => { this.erro.set(error.status === 401 ? 'Entre na sua conta para participar.' : (error.error?.detail ?? 'Não foi possível participar desta sessão.')); },
    });
  }

  sair(session: StudySession): void {
    this.api.sairStudySession(session.id).subscribe({
      next: (updated) => { this.atualizar(updated); this.sucesso.set('Você saiu da sessão e a vaga foi liberada.'); this.erro.set(''); },
      error: () => { this.erro.set('Não foi possível cancelar sua participação.'); },
    });
  }

  cancelar(session: StudySession): void {
    this.api.cancelarStudySession(session.id).subscribe({
      next: () => { this.sessions.update((list) => list.filter((item) => item.id !== session.id)); this.sucesso.set('Sessão cancelada.'); this.erro.set(''); },
      error: () => { this.erro.set('Não foi possível cancelar a sessão.'); },
    });
  }

  ajustarNumero(campo: 'durationMinutes' | 'capacity', delta: number): void {
    const limites = { durationMinutes: { min: 15, max: 600 }, capacity: { min: 1, max: 100 } }[campo];
    const atual = Number(this[campo]()) || limites.min;
    this[campo].set(Math.min(limites.max, Math.max(limites.min, atual + delta)));
  }

  private atualizar(updated: StudySession): void {
    this.sessions.update((list) => list.map((session) => session.id === updated.id ? updated : session));
  }
  formatarData(value: string): string { return new Date(value).toLocaleString('pt-BR', { dateStyle: 'medium', timeStyle: 'short' }); }

  private rolarEFocar(formId: string, inputId: string): void {
    const form = document.getElementById(formId);
    const input = document.getElementById(inputId) as HTMLInputElement | null;
    const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    form?.scrollIntoView({ behavior: reduced ? 'auto' : 'smooth', block: 'start' });
    input?.focus();
  }
}
