import { provideHttpClient } from '@angular/common/http';
import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';

import { Auth } from '../../services/auth';
import { Header } from './header';

@Component({ standalone: true, template: '' })
class StubPage {}

describe('Header', () => {
  let component: Header;
  let fixture: ComponentFixture<Header>;
  let auth: Auth;
  let router: Router;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Header],
      providers: [
        provideRouter([
          { path: '', component: StubPage },
          { path: 'sessoes', component: StubPage },
          { path: 'playlists', component: StubPage },
          { path: 'eventos', component: StubPage },
          { path: 'entrar', component: StubPage },
          { path: 'perfil', component: StubPage },
          { path: 'perfil/visualizar', component: StubPage },
        ]),
        provideHttpClient(),
      ],
    }).compileComponents();

    fixture = TestBed.createComponent(Header);
    component = fixture.componentInstance;
    auth = TestBed.inject(Auth);
    router = TestBed.inject(Router);
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should toggle menu and reflect aria-expanded', () => {
    const button: HTMLButtonElement = fixture.nativeElement.querySelector('.menu-toggle');
    const header: HTMLElement = fixture.nativeElement.querySelector('.header');

    expect(component.menuAberto()).toBe(false);
    expect(button.getAttribute('aria-expanded')).toBe('false');
    expect(header.classList.contains('menu-open')).toBe(false);

    button.click();
    fixture.detectChanges();

    expect(component.menuAberto()).toBe(true);
    expect(button.getAttribute('aria-expanded')).toBe('true');
    expect(button.getAttribute('aria-label')).toBe('Fechar menu');
    expect(header.classList.contains('menu-open')).toBe(true);

    component.fecharMenu();
    fixture.detectChanges();

    expect(component.menuAberto()).toBe(false);
    expect(button.getAttribute('aria-expanded')).toBe('false');
    expect(button.getAttribute('aria-label')).toBe('Abrir menu');
    expect(header.classList.contains('menu-open')).toBe(false);
  });

  it('should close the menu on Escape', () => {
    component.menuAberto.set(true);
    fixture.detectChanges();

    document.dispatchEvent(new KeyboardEvent('keydown', { key: 'Escape' }));
    fixture.detectChanges();

    expect(component.menuAberto()).toBe(false);
  });

  it('should close the menu when resizing above 850px', () => {
    component.menuAberto.set(true);
    Object.defineProperty(window, 'innerWidth', { configurable: true, value: 1280 });

    window.dispatchEvent(new Event('resize'));
    fixture.detectChanges();

    expect(component.menuAberto()).toBe(false);
  });

  it('should close the menu on navigation', async () => {
    component.menuAberto.set(true);
    await router.navigateByUrl('/');
    fixture.detectChanges();

    expect(component.menuAberto()).toBe(false);
  });

  it('should mark the active route with aria-current="page"', async () => {
    await router.navigateByUrl('/sessoes');
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();

    const activeLink: HTMLAnchorElement | null = fixture.nativeElement.querySelector(
      '.navigation a.active',
    );
    expect(activeLink?.getAttribute('aria-current')).toBe('page');
    expect(activeLink?.textContent?.trim()).toBe('Study Sessions');

    const homeLink: HTMLAnchorElement | null = fixture.nativeElement.querySelector(
      '.navigation a[href="/"]',
    );
    expect(homeLink?.classList.contains('active')).toBe(false);
    expect(homeLink?.hasAttribute('aria-current')).toBe(false);
  });

  it('should expose account actions for guests and authenticated users', () => {
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Entrar');

    auth.user.set({
      id: '1',
      email: 'a@b.com',
      role: 'STUDENT',
      displayName: 'Ana Silva'
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Meu perfil');
    expect(fixture.nativeElement.textContent).toContain('Sair');
    expect(fixture.nativeElement.textContent).toContain('AN');
    const avatarLinks = fixture.nativeElement.querySelectorAll('a.profile-link[href="/perfil/visualizar"]');
    expect(avatarLinks.length).toBe(2);
    const editLink: HTMLAnchorElement | null = fixture.nativeElement.querySelector('.header-actions .header-login[href="/perfil"]');
    expect(editLink?.textContent?.trim()).toBe('Meu perfil');
  });

  it('should open the profile when the avatar is clicked', async () => {
    auth.user.set({ id: '1', email: 'a@b.com', role: 'STUDENT', displayName: 'Ana Silva' });
    fixture.detectChanges();

    const avatar: HTMLAnchorElement = fixture.nativeElement.querySelector('.header-actions .profile-link');
    avatar.click();
    await fixture.whenStable();

    expect(router.url).toBe('/perfil/visualizar');
  });
});
