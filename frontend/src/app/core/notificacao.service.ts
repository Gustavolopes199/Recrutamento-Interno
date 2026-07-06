import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { Notificacao } from './models';

@Injectable({ providedIn: 'root' })
export class NotificacaoService {
  private readonly http = inject(HttpClient);

  readonly naoLidas = signal(0);

  minhas(): Observable<Notificacao[]> {
    return this.http.get<Notificacao[]>('/api/notificacoes');
  }

  atualizarContador(): void {
    this.http.get<{ total: number }>('/api/notificacoes/nao-lidas/count').subscribe({
      next: (res) => this.naoLidas.set(res.total),
      error: () => {},
    });
  }

  marcarComoLida(id: number): Observable<Notificacao> {
    return this.http.patch<Notificacao>(`/api/notificacoes/${id}/lida`, {}).pipe(
      tap(() => this.naoLidas.update((total) => Math.max(0, total - 1)))
    );
  }
}
