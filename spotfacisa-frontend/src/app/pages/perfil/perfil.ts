import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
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
  constructor(private api: Api) {}
  ngOnInit(): void {
    this.api.meuPerfil().subscribe({ next: (profile) => { this.profile = profile; }, error: () => { this.erro = 'Entre na sua conta para editar seu perfil.'; } });
  }
  salvar(): void {
    this.erro = ''; this.sucesso = ''; this.carregando = true;
    const { displayName, course, period, musicInterests, subjects, studyAvailability, visibility } = this.profile;
    this.api.atualizarPerfil({ displayName, course, period, musicInterests, subjects, studyAvailability, visibility }).subscribe({
      next: (profile) => { this.profile = profile; this.sucesso = 'Perfil atualizado. As alterações já foram salvas.'; this.carregando = false; },
      error: () => { this.erro = 'Não foi possível salvar o perfil. Confira os campos e tente novamente.'; this.carregando = false; },
    });
  }
}
