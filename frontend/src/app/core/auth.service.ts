import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { LoginResponse } from './models';

const STORAGE_KEY = 'recrutamento.auth';

interface SessaoUsuario {
  token: string;
  email: string;
  role: string;
  nome: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly sessao = signal<SessaoUsuario | null>(this.carregarSessao());

  readonly usuario = computed(() => this.sessao());
  readonly autenticado = computed(() => this.sessao() !== null);
  readonly isAdmin = computed(() => this.sessao()?.role === 'ADMIN');

  login(email: string, password: string): Observable<LoginResponse> {
    return this.http.post<LoginResponse>('/api/auth/login', { email, password }).pipe(
      tap((res) => {
        const sessao: SessaoUsuario = {
          token: res.token,
          email: res.email,
          role: res.role,
          nome: res.nome,
        };
        localStorage.setItem(STORAGE_KEY, JSON.stringify(sessao));
        this.sessao.set(sessao);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.sessao.set(null);
    this.router.navigate(['/login']);
  }

  get token(): string | null {
    return this.sessao()?.token ?? null;
  }

  private carregarSessao(): SessaoUsuario | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return null;
    }
    try {
      const sessao = JSON.parse(raw) as SessaoUsuario;
      return this.tokenExpirado(sessao.token) ? null : sessao;
    } catch {
      return null;
    }
  }

  private tokenExpirado(token: string): boolean {
    try {
      const payload = JSON.parse(atob(token.split('.')[1]));
      return typeof payload.exp === 'number' && payload.exp * 1000 <= Date.now();
    } catch {
      return true;
    }
  }
}
