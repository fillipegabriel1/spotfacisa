import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { tap } from 'rxjs';

export interface AuthUser {
  id: string;
  email: string;
  role: string;
  displayName: string;
}

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly apiUrl = 'http://localhost:8080/api/v1/auth';
  private readonly storageKey = 'spotfacisa.auth.session';
  private authorization: string | null = null;
  readonly user = signal<AuthUser | null>(null);

  constructor(private http: HttpClient) {
    this.restoreSession();
  }

  register(email: string, password: string, displayName: string) {
    return this.http.post<AuthUser>(`${this.apiUrl}/register`, { email, password, displayName });
  }

  login(email: string, password: string) {
    const authorization = `Basic ${this.base64Utf8(`${email.trim().toLowerCase()}:${password}`)}`;
    return this.http.post<AuthUser>(`${this.apiUrl}/login`, { email, password }, {
      headers: new HttpHeaders({ Authorization: authorization }),
    }).pipe(tap((user) => {
      this.authorization = authorization;
      this.user.set(user);
      this.persistSession(user);
    }));
  }

  logout(): void {
    this.authorization = null;
    this.user.set(null);
    this.clearStoredSession();
  }

  authorizationHeader(): string | null {
    return this.authorization;
  }

  private base64Utf8(value: string): string {
    const bytes = new TextEncoder().encode(value);
    let binary = '';
    bytes.forEach((byte) => binary += String.fromCharCode(byte));
    return btoa(binary);
  }

  private restoreSession(): void {
    try {
      const stored = sessionStorage.getItem(this.storageKey);
      if (!stored) return;

      const session = JSON.parse(stored) as { authorization?: unknown; user?: AuthUser };
      if (typeof session.authorization !== 'string' || !session.authorization.startsWith('Basic ') || !session.user?.email) {
        this.clearStoredSession();
        return;
      }

      this.authorization = session.authorization;
      this.user.set(session.user);
      this.http.get<AuthUser>(`${this.apiUrl}/me`, {
        headers: new HttpHeaders({ Authorization: this.authorization }),
      }).subscribe({
        next: (user) => {
          this.user.set(user);
          this.persistSession(user);
        },
        error: (error: { status?: number }) => {
          if (error.status === 401 || error.status === 403) this.logout();
        },
      });
    } catch {
      this.clearStoredSession();
    }
  }

  private persistSession(user: AuthUser): void {
    if (!this.authorization) return;
    try {
      sessionStorage.setItem(this.storageKey, JSON.stringify({ authorization: this.authorization, user }));
    } catch {
      // If browser storage is unavailable, authentication still works for this page load.
    }
  }

  private clearStoredSession(): void {
    try {
      sessionStorage.removeItem(this.storageKey);
    } catch {
      // Ignore unavailable browser storage.
    }
  }
}
