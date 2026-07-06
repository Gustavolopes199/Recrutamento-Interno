import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { StatusVaga, Vaga, VagaRequest } from './models';

@Injectable({ providedIn: 'root' })
export class VagaService {
  private readonly http = inject(HttpClient);

  listar(status?: StatusVaga): Observable<Vaga[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Vaga[]>('/api/vagas', { params });
  }

  buscarPorId(id: number): Observable<Vaga> {
    return this.http.get<Vaga>(`/api/vagas/${id}`);
  }

  criar(request: VagaRequest): Observable<Vaga> {
    return this.http.post<Vaga>('/api/vagas', request);
  }

  atualizar(id: number, request: VagaRequest): Observable<Vaga> {
    return this.http.put<Vaga>(`/api/vagas/${id}`, request);
  }

  excluir(id: number): Observable<void> {
    return this.http.delete<void>(`/api/vagas/${id}`);
  }
}
