import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CandidaturaService } from '../../core/candidatura.service';
import { Candidatura } from '../../core/models';

@Component({
  selector: 'app-minhas-candidaturas',
  imports: [DatePipe, RouterLink],
  templateUrl: './minhas-candidaturas.html',
  styleUrl: './minhas-candidaturas.scss',
})
export class MinhasCandidaturas {
  private readonly candidaturaService = inject(CandidaturaService);

  readonly candidaturas = signal<Candidatura[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  constructor() {
    this.candidaturaService.minhas().subscribe({
      next: (candidaturas) => {
        this.candidaturas.set(candidaturas);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar suas candidaturas.');
        this.carregando.set(false);
      },
    });
  }
}
