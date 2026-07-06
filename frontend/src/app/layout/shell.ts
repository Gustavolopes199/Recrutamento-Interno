import { Component, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter, timer } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { NotificacaoService } from '../core/notificacao.service';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  private readonly router = inject(Router);

  readonly auth = inject(AuthService);
  readonly notificacoes = inject(NotificacaoService);
  readonly menuAberto = signal(false);

  constructor() {
    timer(0, 30000)
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.notificacoes.atualizarContador());

    this.router.events
      .pipe(
        filter((e) => e instanceof NavigationEnd),
        takeUntilDestroyed()
      )
      .subscribe(() => this.notificacoes.atualizarContador());
  }

  alternarMenu(): void {
    this.menuAberto.update((aberto) => !aberto);
  }

  fecharMenu(): void {
    this.menuAberto.set(false);
  }

  sair(): void {
    this.auth.logout();
  }
}
