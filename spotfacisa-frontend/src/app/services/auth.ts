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
  private authorization: string | null = null;
  readonly user = signal<AuthUser | null>(null);

  constructor(private http: HttpClient) {}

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
    }));
  }

  logout(): void {
    this.authorization = null;
    this.user.set(null);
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
}
