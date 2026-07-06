import { Component, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import { CandidaturaService } from '../../core/candidatura.service';
import { VagaService } from '../../core/vaga.service';
import { StatusVaga, Vaga } from '../../core/models';

@Component({
  selector: 'app-vagas-list',
  imports: [RouterLink, DatePipe],
  templateUrl: './vagas-list.html',
  styleUrl: './vagas-list.scss',
})
export class VagasList {
  private readonly vagaService = inject(VagaService);
  private readonly candidaturaService = inject(CandidaturaService);

  readonly auth = inject(AuthService);
  readonly vagas = signal<Vaga[]>([]);
  readonly vagasCandidatadas = signal<Set<number>>(new Set());
  readonly filtroStatus = signal<StatusVaga | ''>('');
  readonly busca = signal('');
  readonly carregando = signal(true);
  readonly mensagem = signal<string | null>(null);
  readonly erro = signal<string | null>(null);

  readonly vagasFiltradas = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    if (!termo) {
      return this.vagas();
    }
    return this.vagas().filter(
      (v) =>
        v.titulo.toLowerCase().includes(termo) ||
        v.descricao.toLowerCase().includes(termo) ||
        v.requisitos.toLowerCase().includes(termo)
    );
  });

  constructor() {
    this.carregar();
    this.candidaturaService.minhas().subscribe({
      next: (candidaturas) =>
        this.vagasCandidatadas.set(new Set(candidaturas.map((c) => c.vagaId))),
      error: () => {},
    });
  }

  carregar(): void {
    this.carregando.set(true);
    const status = this.filtroStatus() || undefined;
    this.vagaService.listar(status).subscribe({
      next: (vagas) => {
        this.vagas.set(vagas);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Não foi possível carregar as vagas.');
        this.carregando.set(false);
      },
    });
  }

  aoMudarFiltro(valor: string): void {
    this.filtroStatus.set(valor as StatusVaga | '');
    this.carregar();
  }

  candidatar(vaga: Vaga): void {
    this.mensagem.set(null);
    this.erro.set(null);
    this.candidaturaService.candidatar(vaga.id).subscribe({
      next: () => {
        this.vagasCandidatadas.update((set) => new Set(set).add(vaga.id));
        this.mensagem.set(`Candidatura enviada para "${vaga.titulo}".`);
      },
      error: (err) =>
        this.erro.set(err.error?.message ?? 'Não foi possível enviar a candidatura.'),
    });
  }

  excluir(vaga: Vaga): void {
    if (!confirm(`Excluir a vaga "${vaga.titulo}"?`)) {
      return;
    }
    this.mensagem.set(null);
    this.erro.set(null);
    this.vagaService.excluir(vaga.id).subscribe({
      next: () => {
        this.vagas.update((vagas) => vagas.filter((v) => v.id !== vaga.id));
        this.mensagem.set(`Vaga "${vaga.titulo}" excluída.`);
      },
      error: (err) =>
        this.erro.set(err.error?.message ?? 'Não foi possível excluir a vaga.'),
    });
  }

  jaCandidatado(vagaId: number): boolean {
    return this.vagasCandidatadas().has(vagaId);
  }
}
