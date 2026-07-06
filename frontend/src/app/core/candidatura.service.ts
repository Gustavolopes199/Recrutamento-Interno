import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { AvaliacaoRequest, Candidatura } from './models';

@Injectable({ providedIn: 'root' })
export class CandidaturaService {
  private readonly http = inject(HttpClient);

  candidatar(vagaId: number): Observable<Candidatura> {
    return this.http.post<Candidatura>('/api/candidaturas', { vagaId });
  }

  minhas(): Observable<Candidatura[]> {
    return this.http.get<Candidatura[]>('/api/candidaturas/minhas');
  }

  porVaga(vagaId: number, tempoMinimoMeses?: number): Observable<Candidatura[]> {
    let params = new HttpParams();
    if (tempoMinimoMeses != null) {
      params = params.set('tempoMinimoMeses', tempoMinimoMeses);
    }
    return this.http.get<Candidatura[]>(`/api/candidaturas/vaga/${vagaId}`, { params });
  }

  avaliar(id: number, request: AvaliacaoRequest): Observable<Candidatura> {
    return this.http.patch<Candidatura>(`/api/candidaturas/${id}/avaliar`, request);
  }
}
