import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { NotificacaoService } from '../../core/notificacao.service';
import { Notificacao } from '../../core/models';

@Component({
  selector: 'app-notificacoes',
  imports: [DatePipe],
  templateUrl: './notificacoes.html',
  styleUrl: './notificacoes.scss',
})
export class Notificacoes {
  private readonly notificacaoService = inject(NotificacaoService);

  readonly notificacoes = signal<Notificacao[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  constructor() {
    this.notificacaoService.minhas().subscribe({
      next: (notificacoes) => {
        this.notificacoes.set(notificacoes);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as notificações.');
        this.carregando.set(false);
      },
    });
  }

  marcarComoLida(notificacao: Notificacao): void {
    if (notificacao.lida) {
      return;
    }
    this.notificacaoService.marcarComoLida(notificacao.id).subscribe({
      next: (atualizada) =>
        this.notificacoes.update((lista) =>
          lista.map((n) => (n.id === atualizada.id ? atualizada : n))
        ),
      error: () => {},
    });
  }
}
