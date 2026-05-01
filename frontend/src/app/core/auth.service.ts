import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { environment } from '../../environments/environment';
import { AuthResponse, UserProfile, UserSummary } from './models';

const API_URL = environment.apiUrl;
const SESSION_STORAGE_KEY = 'course-platform-session';

interface SessionState {
  token: string;
  expiresAt: number;
  user: UserSummary;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly sessionState = signal<SessionState | null>(this.readSession());

  readonly session = computed(() => this.sessionState());
  readonly token = computed(() => this.sessionState()?.token ?? null);
  readonly currentUser = computed(() => this.sessionState()?.user ?? null);
  readonly isAuthenticated = computed(() => this.sessionState() !== null);
  readonly isAdmin = computed(() => this.sessionState()?.user.role === 'ADMIN');

  login(payload: { email: string; password: string }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/auth/login`, payload).pipe(
      tap((response) => this.persistSession(response)),
    );
  }

  register(payload: {
    fullName: string;
    email: string;
    password: string;
    role: 'STUDENT' | 'INSTRUCTOR';
  }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${API_URL}/auth/register`, payload).pipe(
      tap((response) => this.persistSession(response)),
    );
  }

  fetchProfile(): Observable<UserProfile> {
    return this.http.get<UserProfile>(`${API_URL}/users/me`);
  }

  roleLabel(role?: UserSummary['role'] | null): string {
    switch (role) {
      case 'ADMIN':
        return 'Администратор';
      case 'INSTRUCTOR':
        return 'Преподаватель';
      case 'STUDENT':
        return 'Студент';
      default:
        return 'Гость';
    }
  }

  logout(): void {
    this.sessionState.set(null);
    localStorage.removeItem(SESSION_STORAGE_KEY);
  }

  private persistSession(response: AuthResponse): void {
    const session: SessionState = {
      token: response.token,
      expiresAt: Date.now() + response.expiresInMillis,
      user: response.user,
    };

    this.sessionState.set(session);
    localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(session));
  }

  private readSession(): SessionState | null {
    const raw = localStorage.getItem(SESSION_STORAGE_KEY);
    if (!raw) {
      return null;
    }

    try {
      const parsed = JSON.parse(raw) as Partial<SessionState> & { expiresInMillis?: number };
      const expiresAt = typeof parsed.expiresAt === 'number'
        ? parsed.expiresAt
        : typeof parsed.expiresInMillis === 'number'
          ? Date.now() + parsed.expiresInMillis
          : 0;

      if (!parsed.token || !parsed.user || !expiresAt || expiresAt <= Date.now()) {
        localStorage.removeItem(SESSION_STORAGE_KEY);
        return null;
      }

      return {
        token: parsed.token,
        expiresAt,
        user: parsed.user,
      };
    } catch {
      localStorage.removeItem(SESSION_STORAGE_KEY);
      return null;
    }
  }
}
