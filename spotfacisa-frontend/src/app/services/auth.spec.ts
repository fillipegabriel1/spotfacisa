import { provideHttpClient, HttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Auth, AuthUser } from './auth';
import { authInterceptor } from './auth.interceptor';

const storageKey = 'spotfacisa.auth.session';
const user: AuthUser = { id: 'user-1', email: 'ana@example.org', role: 'STUDENT', displayName: 'Ana' };

describe('Auth', () => {
  let service: Auth;
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.removeItem(storageKey);
    TestBed.configureTestingModule({ providers: [provideHttpClient(withInterceptors([authInterceptor])), provideHttpClientTesting()] });
    service = TestBed.inject(Auth);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.removeItem(storageKey);
  });

  it('restores authentication after a page reload and refreshes the user from the API', () => {
    service.login('ana@example.org', 'senha-segura').subscribe();
    const login = http.expectOne('http://localhost:8080/api/v1/auth/login');
    expect(login.request.headers.has('Authorization')).toBe(false);
    login.flush(user);

    const saved = JSON.parse(sessionStorage.getItem(storageKey) ?? '{}');
    expect(saved.authorization).toMatch(/^Basic /);
    expect(service.user()).toEqual(user);

    const restored = new Auth(TestBed.inject(HttpClient));
    expect(restored.user()).toEqual(user);
    const me = http.expectOne('http://localhost:8080/api/v1/auth/me');
    expect(me.request.headers.get('Authorization')).toBe(saved.authorization);
    me.flush(user);
    expect(restored.user()).toEqual(user);
  });

  it('clears a stored session when the server rejects the credentials', () => {
    sessionStorage.setItem(storageKey, JSON.stringify({ authorization: 'Basic invalid', user }));
    const restored = new Auth(TestBed.inject(HttpClient));

    expect(restored.user()).toEqual(user);
    http.expectOne('http://localhost:8080/api/v1/auth/me').flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(restored.user()).toBeNull();
    expect(sessionStorage.getItem(storageKey)).toBeNull();
  });

  it('removes the session when the user explicitly logs out', () => {
    service.login('ana@example.org', 'senha-segura').subscribe();
    http.expectOne('http://localhost:8080/api/v1/auth/login').flush(user);

    service.logout();

    expect(service.user()).toBeNull();
    expect(service.authorizationHeader()).toBeNull();
    expect(sessionStorage.getItem(storageKey)).toBeNull();
  });

  it('does not attach a previous session to a new registration request', () => {
    service.login('ana@example.org', 'senha-segura').subscribe();
    http.expectOne('http://localhost:8080/api/v1/auth/login').flush(user);

    service.register('nova@example.org', 'senha-segura', 'Nova').subscribe();
    const registration = http.expectOne('http://localhost:8080/api/v1/auth/register');
    expect(registration.request.headers.has('Authorization')).toBe(false);
    registration.flush({ ...user, email: 'nova@example.org' });
  });
});
