import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { AuthResponse } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly api = '/api/auth';

  register(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.api}/register`, { username, password }).pipe(
      tap((res) => this.setToken(res.token))
    );
  }

  login(username: string, password: string): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.api}/login`, { username, password }).pipe(
      tap((res) => this.setToken(res.token))
    );
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem('token');
  }

  token(): string | null {
    return localStorage.getItem('token');
  }

  logout(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('lastResult');
    localStorage.removeItem('quizState');
    sessionStorage.clear();
  }

  username(): string | null {
    const token = this.token();
    if (!token) {
      return null;
    }

    const payload = token.split('.')[1];
    try {
      const decoded = JSON.parse(atob(payload));
      return decoded.sub;
    } catch {
      return null;
    }
  }

  private setToken(token: string): void {
    localStorage.setItem('token', token);
  }
}

