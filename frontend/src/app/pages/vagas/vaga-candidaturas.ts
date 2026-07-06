import { Component, inject, input, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { CandidaturaService } from '../../core/candidatura.service';
import { VagaService } from '../../core/vaga.service';
import { Candidatura, StatusCandidatura, Vaga } from '../../core/models';

@Component({
  selector: 'app-vaga-candidaturas',
  imports: [DatePipe, FormsModule, RouterLink],
  templateUrl: './vaga-candidaturas.html',
  styleUrl: './vaga-candidaturas.scss',
})
export class VagaCandidaturas {
  private readonly candidaturaService = inject(CandidaturaService);
  private readonly vagaService = inject(VagaService);

  readonly id = input.required<string>();

  readonly vaga = signal<Vaga | null>(null);
  readonly candidaturas = signal<Candidatura[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly mensagem = signal<string | null>(null);

  tempoMinimo: number | null = null;
  readonly avaliandoId = signal<number | null>(null);
  statusAvaliacao: StatusCandidatura = 'ANALISE';
  feedbackAvaliacao = '';

  ngOnInit(): void {
    this.vagaService.buscarPorId(Number(this.id())).subscribe({
      next: (vaga) => this.vaga.set(vaga),
      error: () => this.erro.set('Vaga não encontrada.'),
    });
    this.carregar();
  }

  carregar(): void {
    this.carregando.set(true);
    this.candidaturaService
      .porVaga(Number(this.id()), this.tempoMinimo ?? undefined)
      .subscribe({
        next: (candidaturas) => {
          this.candidaturas.set(candidaturas);
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set('Não foi possível carregar as candidaturas.');
          this.carregando.set(false);
        },
      });
  }

  abrirAvaliacao(candidatura: Candidatura): void {
    this.avaliandoId.set(candidatura.id);
    this.statusAvaliacao = candidatura.status === 'PENDENTE' ? 'ANALISE' : candidatura.status;
    this.feedbackAvaliacao = candidatura.feedback ?? '';
    this.mensagem.set(null);
    this.erro.set(null);
  }

  cancelarAvaliacao(): void {
    this.avaliandoId.set(null);
  }

  confirmarAvaliacao(candidatura: Candidatura): void {
    this.candidaturaService
      .avaliar(candidatura.id, {
        status: this.statusAvaliacao,
        feedback: this.feedbackAvaliacao.trim() || undefined,
      })
      .subscribe({
        next: (atualizada) => {
          this.candidaturas.update((lista) =>
            lista.map((c) => (c.id === atualizada.id ? atualizada : c))
          );
          this.avaliandoId.set(null);
          this.mensagem.set(`Candidatura de ${atualizada.candidatoNome} avaliada.`);
        },
        error: (err) =>
          this.erro.set(err.error?.message ?? 'Não foi possível avaliar a candidatura.'),
      });
  }
}
