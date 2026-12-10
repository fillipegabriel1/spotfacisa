import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Artista } from '../models/artista';
import { Musica } from '../models/musica';
import { CampusEvent, Playlist, PlaylistTrack, ProfileVisibility, StudentProfile, StudySession } from '../models/comunidade';

@Injectable({
  providedIn: 'root'
})
export class Api {

  private apiUrl = 'http://localhost:8080';
  private v1Url = `${this.apiUrl}/api/v1`;

  constructor(private http: HttpClient) {}

  listarArtistas(): Observable<Artista[]> {
    return this.http.get<Artista[]>(
      `${this.apiUrl}/artistas`
    );
  }

  buscarArtista(id: number): Observable<Artista> {
    return this.http.get<Artista>(
      `${this.apiUrl}/artistas/${id}`
    );
  }

  criarArtista(artista: Artista): Observable<Artista> {
    return this.http.post<Artista>(
      `${this.apiUrl}/artistas`,
      artista
    );
  }

  atualizarArtista(
    id: number,
    artista: Artista
  ): Observable<Artista> {
    return this.http.put<Artista>(
      `${this.apiUrl}/artistas/${id}`,
      artista
    );
  }

  deletarArtista(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/artistas/${id}`
    );
  }

  listarMusicas(): Observable<Musica[]> {
    return this.http.get<Musica[]>(
      `${this.apiUrl}/musicas`
    );
  }

  buscarMusica(id: number): Observable<Musica> {
    return this.http.get<Musica>(
      `${this.apiUrl}/musicas/${id}`
    );
  }

  criarMusica(musica: Musica): Observable<Musica> {
    return this.http.post<Musica>(
      `${this.apiUrl}/musicas`,
      musica
    );
  }

  atualizarMusica(
    id: number,
    musica: Musica
  ): Observable<Musica> {
    return this.http.put<Musica>(
      `${this.apiUrl}/musicas/${id}`,
      musica
    );
  }

  deletarMusica(id: number): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}/musicas/${id}`
    );
  }

  listarStudySessions(): Observable<StudySession[]> {
    return this.http.get<StudySession[]>(`${this.v1Url}/study-sessions`);
  }

  minhasStudySessions(): Observable<StudySession[]> {
    return this.http.get<StudySession[]>(`${this.v1Url}/study-sessions/mine`);
  }

  criarStudySession(session: Omit<StudySession, 'id' | 'participantCount' | 'status' | 'isParticipant' | 'isCreator'>): Observable<StudySession> {
    return this.http.post<StudySession>(`${this.v1Url}/study-sessions`, session);
  }

  participarStudySession(id: string): Observable<StudySession> {
    return this.http.post<StudySession>(`${this.v1Url}/study-sessions/${id}/participants/me`, {});
  }

  sairStudySession(id: string): Observable<StudySession> {
    return this.http.delete<StudySession>(`${this.v1Url}/study-sessions/${id}/participants/me`);
  }

  cancelarStudySession(id: string): Observable<StudySession> {
    return this.http.delete<StudySession>(`${this.v1Url}/study-sessions/${id}`);
  }

  listarPlaylists(): Observable<Playlist[]> {
    return this.http.get<Playlist[]>(`${this.v1Url}/playlists`);
  }

  minhasPlaylists(): Observable<Playlist[]> {
    return this.http.get<Playlist[]>(`${this.v1Url}/playlists/mine`);
  }

  criarPlaylist(playlist: Pick<Playlist, 'title' | 'context' | 'description' | 'visibility'>): Observable<Playlist> {
    return this.http.post<Playlist>(`${this.v1Url}/playlists`, playlist);
  }

  adicionarFaixa(id: string, track: PlaylistTrack): Observable<Playlist> {
    return this.http.post<Playlist>(`${this.v1Url}/playlists/${id}/tracks`, track);
  }

  listarEventos(): Observable<CampusEvent[]> {
    return this.http.get<CampusEvent[]>(`${this.v1Url}/events`);
  }

  meusEventos(): Observable<CampusEvent[]> {
    return this.http.get<CampusEvent[]>(`${this.v1Url}/events/mine`);
  }

  criarEvento(event: Omit<CampusEvent, 'id' | 'organizerDisplayName'>): Observable<CampusEvent> {
    return this.http.post<CampusEvent>(`${this.v1Url}/events`, event);
  }

  denunciar(targetType: string, targetId: string, reason: string, details: string): Observable<unknown> {
    return this.http.post(`${this.v1Url}/reports`, { targetType, targetId, reason, details });
  }

  meuPerfil(): Observable<StudentProfile> {
    return this.http.get<StudentProfile>(`${this.v1Url}/profiles/me`);
  }

  atualizarPerfil(profile: Partial<StudentProfile> & { visibility?: Record<string, ProfileVisibility> }): Observable<StudentProfile> {
    return this.http.patch<StudentProfile>(`${this.v1Url}/profiles/me`, profile);
  }
}
