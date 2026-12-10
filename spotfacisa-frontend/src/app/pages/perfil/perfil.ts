import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { timeout } from 'rxjs';
import { Api } from '../../services/api';
import { StudentProfile } from '../../models/comunidade';

@Component({ selector: 'app-perfil', imports: [FormsModule, RouterLink], templateUrl: './perfil.html', styleUrl: './perfil.css' })
export class Perfil implements OnInit {
  readonly fields: Array<{ key: 'course' | 'period' | 'musicInterests' | 'subjects' | 'studyAvailability'; label: string }> = [
    { key: 'course', label: 'Curso' },
    { key: 'period', label: 'Período' },
    { key: 'musicInterests', label: 'Interesses musicais' },
    { key: 'subjects', label: 'Disciplinas de interesse' },
    { key: 'studyAvailability', label: 'Disponibilidade para estudar' },
  ];
  profile: StudentProfile = { id: '', displayName: '', visibility: { course: 'PRIVATE', period: 'PRIVATE', musicInterests: 'PRIVATE', subjects: 'PRIVATE', studyAvailability: 'PRIVATE' } };
  erro = '';
  sucesso = '';
  carregando = false;
  carregandoPerfil = true;
  perfilCarregado = false;
  erroSessao = false;
  erroDeCarregamento = false;
  constructor(private api: Api, private changeDetector: ChangeDetectorRef) {}
  ngOnInit(): void {
    this.carregarPerfil();
  }
  carregarPerfil(): void {
    this.erro = '';
    this.sucesso = '';
    this.erroSessao = false;
    this.erroDeCarregamento = false;
    this.carregandoPerfil = true;
    this.api.meuPerfil().pipe(timeout({ first: 10000 })).subscribe({
      next: (profile) => {
        this.profile = profile;
        this.perfilCarregado = true;
        this.carregandoPerfil = false;
        this.changeDetector.markForCheck();
      },
      error: (error) => {
        this.carregandoPerfil = false;
        this.erroSessao = error.status === 401 || error.status === 403;
        this.erroDeCarregamento = !this.erroSessao;
        this.erro = this.erroSessao
          ? 'Sua sessão expirou. Entre novamente para editar seu perfil.'
          : 'Não foi possível carregar seu perfil. Verifique a conexão e tente novamente.';
        this.changeDetector.markForCheck();
      },
    });
  }
  salvar(): void {
    this.erro = ''; this.sucesso = ''; this.carregando = true;
    const { displayName, course, period, musicInterests, subjects, studyAvailability, visibility } = this.profile;
    this.api.atualizarPerfil({ displayName, course, period, musicInterests, subjects, studyAvailability, visibility })
      .pipe(timeout({ first: 10000 })).subscribe({
      next: (profile) => {
        this.profile = profile;
        this.sucesso = 'Perfil atualizado. As alterações já foram salvas.';
        this.carregando = false;
        this.changeDetector.markForCheck();
      },
      error: () => {
        this.erro = 'Não foi possível salvar o perfil. Confira os campos e tente novamente.';
        this.carregando = false;
        this.changeDetector.markForCheck();
      },
    });
  }
}
