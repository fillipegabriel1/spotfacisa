import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { Api } from '../../services/api';
import { Auth } from '../../services/auth';
import { ToastService } from '../../services/toast';
import { CampusEvent } from '../../models/comunidade';

@Component({ selector: 'app-eventos', imports: [FormsModule, RouterLink], templateUrl: './eventos.html', styleUrl: './eventos.css' })
export class Eventos implements OnInit {
  events: CampusEvent[] = [];
  title = ''; description = ''; startsAt = ''; location = ''; rules = '';
  visibility: 'COMMUNITY' | 'PUBLIC' = 'COMMUNITY';
  targetId = ''; reason = 'OTHER'; details = '';
  erro = ''; sucesso = '';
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
    this.api.listarEventos().pipe(
      finalize(() => {
        this.carregandoLista = false;
        this.cdr.detectChanges();
      }),
    ).subscribe({
      next: (events) => { this.events = events; },
      error: () => { this.erro = 'Não foi possível carregar os eventos.'; },
    });
  }
  focarCriacao(): void {
    if (!this.auth.user()) {
      void this.router.navigate(['/entrar'], { queryParams: { returnUrl: '/eventos#form-criar-evento' } });
      return;
    }
    const form = document.getElementById('form-criar-evento');
    if (!form) {
      void this.router.navigate(['/entrar'], { queryParams: { returnUrl: '/eventos#form-criar-evento' } });
      return;
    }
    const input = document.getElementById('input-titulo-evento') as HTMLInputElement | null;
    const reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    form.scrollIntoView({ behavior: reduced ? 'auto' : 'smooth', block: 'start' });
    input?.focus();
  }
  criar(): void {
    this.sucesso = '';
    this.api.criarEvento({ title: this.title, description: this.description, startsAt: new Date(this.startsAt).toISOString(), location: this.location, rules: this.rules, visibility: this.visibility }).subscribe({
      next: (event) => {
        this.events = [event, ...this.events];
        this.title = '';
        this.description = '';
        this.startsAt = '';
        this.location = '';
        this.rules = '';
        this.visibility = 'COMMUNITY';
        this.erro = '';
        this.toast.sucesso('Evento publicado para a comunidade.');
      },
      error: (error) => {
        const mensagem = error.status === 401
          ? 'Entre na sua conta para publicar um evento.'
          : 'Não foi possível publicar o evento.';
        this.erro = mensagem;
        this.toast.erro(mensagem);
      },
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
