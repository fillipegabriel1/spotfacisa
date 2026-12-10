import { Routes } from '@angular/router';

import { Home } from './pages/home/home';
import { Artistas } from './pages/artistas/artistas';
import { Musicas } from './pages/musicas/musicas';
import { Login } from './pages/login/login';
import { Sessoes } from './pages/sessoes/sessoes';
import { Playlists } from './pages/playlists/playlists';
import { Eventos } from './pages/eventos/eventos';
import { Perfil } from './pages/perfil/perfil';
import { PerfilVisualizacao } from './pages/perfil-visualizacao/perfil-visualizacao';

export const routes: Routes = [
  {
    path: 'entrar',
    component: Login
  },
  { path: 'sessoes', component: Sessoes },
  { path: 'playlists', component: Playlists },
  { path: 'eventos', component: Eventos },
  { path: 'perfil/visualizar', component: PerfilVisualizacao },
  { path: 'perfil', component: Perfil },
  {
    path: '',
    component: Home
  },
  {
    path: 'artistas',
    component: Artistas
  },
  {
    path: 'musicas',
    component: Musicas
  },
  {
    path: '**',
    redirectTo: ''
  }
];
