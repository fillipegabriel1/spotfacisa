import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin, timeout } from 'rxjs';
import { Api } from '../../services/api';
import { CampusEvent, Playlist, ProfileVisibility, StudentProfile, StudySession } from '../../models/comunidade';

@Component({
  selector: 'app-perfil-visualizacao',
  imports: [RouterLink],
  templateUrl: './perfil-visualizacao.html',
  styleUrl: './perfil-visualizacao.css',
})
export class PerfilVisualizacao implements OnInit {
  profile: StudentProfile | null = null;
  playlists: Playlist[] = [];
  sessions: StudySession[] = [];
  events: CampusEvent[] = [];
  carregando = true;
  erro = '';
  exigeLogin = false;

  private readonly fields: Array<{ key: keyof Pick<StudentProfile, 'course' | 'period' | 'musicInterests' | 'subjects' | 'studyAvailability'>; label: string }> = [
    { key: 'course', label: 'Curso' },
    { key: 'period', label: 'Período' },
    { key: 'musicInterests', label: 'Interesses musicais' },
    { key: 'subjects', label: 'Disciplinas de interesse' },
    { key: 'studyAvailability', label: 'Disponibilidade para estudar' },
  ];

  constructor(private api: Api, private changeDetector: ChangeDetectorRef) {}

  ngOnInit(): void {
    forkJoin({
      profile: this.api.meuPerfil(),
      playlists: this.api.minhasPlaylists(),
      sessions: this.api.minhasStudySessions(),
      events: this.api.meusEventos(),
    }).pipe(timeout({ first: 10000 })).subscribe({
      next: (data) => {
        this.profile = data.profile;
        this.playlists = data.playlists;
        this.sessions = data.sessions;
        this.events = data.events;
        this.carregando = false;
        this.changeDetector.markForCheck();
      },
      error: (error) => {
        this.exigeLogin = error.status === 401 || error.status === 403;
        this.erro = this.exigeLogin
          ? 'Entre na sua conta para ver seu perfil.'
          : 'Não foi possível carregar seu perfil agora.';
        this.carregando = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  get initials(): string {
    return (this.profile?.displayName ?? '?').trim().split(/\s+/).slice(0, 2).map(part => part[0]).join('').toUpperCase();
  }

  get dadosPerfil(): Array<{ label: string; value: string; visibility: string }> {
    if (!this.profile) return [];
    return this.fields.flatMap(({ key, label }) => {
      const value = this.profile?.[key];
      return value ? [{ label, value, visibility: this.rotuloVisibilidade(this.profile?.visibility[key] ?? 'PRIVATE') }] : [];
    });
  }

  rotuloVisibilidade(value: ProfileVisibility): string {
    return { PRIVATE: 'Somente eu', COMMUNITY: 'Comunidade', PUBLIC: 'Público' }[value];
  }

  rotuloContexto(value: string): string {
    const labels: Record<string, string> = { FOCUS: 'Foco', READING: 'Leitura', REVIEW: 'Revisão', BREAK: 'Intervalo', EVENT: 'Evento' };
    return labels[value] ?? value;
  }

  rotuloStatus(value: string): string {
    const labels: Record<string, string> = { OPEN: 'Aberta', CANCELLED: 'Cancelada', PUBLISHED: 'Publicada' };
    return labels[value] ?? value;
  }

  formatarData(value: string): string {
    return new Date(value).toLocaleString('pt-BR', { dateStyle: 'medium', timeStyle: 'short' });
  }
}
