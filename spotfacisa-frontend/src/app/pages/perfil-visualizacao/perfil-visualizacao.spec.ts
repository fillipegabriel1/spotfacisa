import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { Api } from '../../services/api';
import { PerfilVisualizacao } from './perfil-visualizacao';

describe('PerfilVisualizacao', () => {
  let fixture: ComponentFixture<PerfilVisualizacao>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PerfilVisualizacao],
      providers: [
        provideRouter([]),
        {
          provide: Api,
          useValue: {
            meuPerfil: () => of({
              id: 'profile-1', displayName: 'Ana Nunes', course: 'ADS', period: '4',
              musicInterests: 'Rock alternativo', subjects: 'Algoritmos', studyAvailability: 'Noites',
              visibility: { course: 'PUBLIC', period: 'COMMUNITY', musicInterests: 'PRIVATE', subjects: 'PUBLIC', studyAvailability: 'COMMUNITY' },
            }),
            minhasPlaylists: () => of([{
              id: 'playlist-1', title: 'Som para estudar', context: 'FOCUS', description: 'Faixas tranquilas',
              visibility: 'PUBLIC', tracks: [{ title: 'Faixa teste', artist: 'Artista teste', externalUrl: 'https://open.spotify.com/track/test' }],
            }]),
            minhasStudySessions: () => of([{
              id: 'session-1', title: 'Revisão de algoritmos', startsAt: '2026-12-10T18:00:00Z',
              modality: 'ONLINE', participantCount: 2, capacity: 5, status: 'OPEN',
            }]),
            meusEventos: () => of([{
              id: 'event-1', title: 'Encontro do campus', startsAt: '2026-12-12T18:00:00Z',
              location: 'Bloco A', visibility: 'PUBLIC', status: 'PUBLISHED',
            }]),
          },
        },
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(PerfilVisualizacao);
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
  });

  it('shows saved profile fields and content created by the user', () => {
    const page = fixture.nativeElement as HTMLElement;

    expect(page.querySelector('h1')?.textContent).toContain('Ana Nunes');
    expect(page.textContent).toContain('ADS');
    expect(page.textContent).toContain('Rock alternativo');
    expect(page.textContent).toContain('Som para estudar');
    expect(page.textContent).toContain('Faixa teste');
    expect(page.textContent).toContain('Revisão de algoritmos');
    expect(page.textContent).toContain('Encontro do campus');
    expect(page.querySelector('a.edit-profile')?.getAttribute('href')).toBe('/perfil');
  });
});
