import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { VagaService } from '../../core/vaga.service';
import { StatusVaga } from '../../core/models';

@Component({
  selector: 'app-vaga-form',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './vaga-form.html',
  styleUrl: './vaga-form.scss',
})
export class VagaForm {
  private readonly fb = inject(FormBuilder);
  private readonly vagaService = inject(VagaService);
  private readonly router = inject(Router);

  readonly id = input<string>();

  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly errosCampos = signal<Record<string, string>>({});

  readonly form = this.fb.nonNullable.group({
    titulo: ['', [Validators.required, Validators.maxLength(150)]],
    descricao: ['', Validators.required],
    requisitos: ['', Validators.required],
    status: ['ATIVA' as StatusVaga, Validators.required],
  });

  get editando(): boolean {
    return !!this.id();
  }

  ngOnInit(): void {
    const id = this.id();
    if (id) {
      this.vagaService.buscarPorId(Number(id)).subscribe({
        next: (vaga) =>
          this.form.patchValue({
            titulo: vaga.titulo,
            descricao: vaga.descricao,
            requisitos: vaga.requisitos,
            status: vaga.status,
          }),
        error: () => this.erro.set('Vaga não encontrada.'),
      });
    }
  }

  salvar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.carregando.set(true);
    this.erro.set(null);
    this.errosCampos.set({});

    const dados = this.form.getRawValue();
    const requisicao = this.editando
      ? this.vagaService.atualizar(Number(this.id()), dados)
      : this.vagaService.criar(dados);

    requisicao.subscribe({
      next: () => this.router.navigate(['/vagas']),
      error: (err) => {
        this.carregando.set(false);
        this.errosCampos.set(err.error?.errors ?? {});
        this.erro.set(err.error?.message ?? 'Não foi possível salvar a vaga.');
      },
    });
  }
}
