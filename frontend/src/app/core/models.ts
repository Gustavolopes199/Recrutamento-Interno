export type Role = 'ADMIN' | 'RECRUTADOR' | 'COLABORADOR';

export type StatusVaga = 'ATIVA' | 'INATIVA' | 'PAUSADA' | 'FINALIZADA';

export type StatusCandidatura = 'PENDENTE' | 'ANALISE' | 'APROVADO' | 'REPROVADO';

export interface LoginResponse {
  token: string;
  email: string;
  role: Role;
  nome: string;
}

export interface Vaga {
  id: number;
  titulo: string;
  descricao: string;
  requisitos: string;
  status: StatusVaga;
  criadoPor: string | null;
  criadoEm: string | null;
}

export interface VagaRequest {
  titulo: string;
  descricao: string;
  requisitos: string;
  status?: StatusVaga;
}

export interface Candidatura {
  id: number;
  vagaId: number;
  vagaTitulo: string;
  candidatoNome: string;
  tempoEmpresaMeses: number | null;
  status: StatusCandidatura;
  feedback: string | null;
  candidaturaEm: string;
}

export interface AvaliacaoRequest {
  status: StatusCandidatura;
  feedback?: string;
}

export interface Notificacao {
  id: number;
  mensagem: string;
  lida: boolean;
  enviadaEm: string;
}

export interface ApiError {
  message: string;
  errors?: Record<string, string>;
}
