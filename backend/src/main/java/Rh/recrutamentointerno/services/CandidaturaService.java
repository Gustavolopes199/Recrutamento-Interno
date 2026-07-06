package Rh.recrutamentointerno.services;

import Rh.recrutamentointerno.dto.candidatura.AvaliacaoRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaResponse;
import Rh.recrutamentointerno.exception.BusinessException;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.entity.Candidatura;
import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.StatusCandidatura;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import Rh.recrutamentointerno.repository.CandidaturaRepository;
import Rh.recrutamentointerno.repository.UsuarioRepository;
import Rh.recrutamentointerno.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CandidaturaService {

    private final CandidaturaRepository candidaturaRepository;
    private final VagaRepository vagaRepository;
    private final UsuarioRepository usuarioRepository;
    private final NotificacaoService notificacaoService;

    public CandidaturaService(CandidaturaRepository candidaturaRepository,
                              VagaRepository vagaRepository,
                              UsuarioRepository usuarioRepository,
                              NotificacaoService notificacaoService) {
        this.candidaturaRepository = candidaturaRepository;
        this.vagaRepository = vagaRepository;
        this.usuarioRepository = usuarioRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public CandidaturaResponse candidatar(CandidaturaRequest request, String emailCandidato) {
        Usuario candidato = buscarUsuario(emailCandidato);

        Vaga vaga = vagaRepository.findById(request.getVagaId())
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada: " + request.getVagaId()));

        if (vaga.getStatus() != StatusVaga.ATIVA) {
            throw new BusinessException("A vaga não está ativa para receber candidaturas.");
        }

        if (candidaturaRepository.existsByCandidatoIdAndVagaId(candidato.getId(), vaga.getId())) {
            throw new BusinessException("Você já se candidatou a esta vaga.");
        }

        Candidatura candidatura = new Candidatura();
        candidatura.setCandidato(candidato);
        candidatura.setVaga(vaga);
        candidatura.setStatusCandidatura(StatusCandidatura.PENDENTE);

        Candidatura salva = candidaturaRepository.save(candidatura);

        if (vaga.getCriadoPor() != null) {
            notificacaoService.notificar(vaga.getCriadoPor(),
                    String.format("Nova candidatura de %s para a vaga '%s'.", candidato.getNome(), vaga.getTitulo()));
        }
        notificacaoService.notificar(candidato,
                String.format("Sua candidatura para a vaga '%s' foi registrada com sucesso.", vaga.getTitulo()));

        return CandidaturaResponse.from(salva);
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listarMinhas(String emailCandidato) {
        Usuario candidato = buscarUsuario(emailCandidato);
        return candidaturaRepository.findByCandidatoId(candidato.getId())
                .stream().map(CandidaturaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CandidaturaResponse> listarPorVaga(Long vagaId, Integer tempoMinimoMeses) {
        if (!vagaRepository.existsById(vagaId)) {
            throw new ResourceNotFoundException("Vaga não encontrada: " + vagaId);
        }
        return candidaturaRepository.findByVagaId(vagaId).stream()
                .filter(candidatura -> atendeTempoMinimo(candidatura, tempoMinimoMeses))
                .map(CandidaturaResponse::from)
                .toList();
    }

    @Transactional
    public CandidaturaResponse avaliar(Long id, AvaliacaoRequest request) {
        Candidatura candidatura = candidaturaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidatura não encontrada: " + id));

        if (request.getStatus() == StatusCandidatura.PENDENTE) {
            throw new BusinessException("Uma avaliação não pode retornar a candidatura para PENDENTE.");
        }

        candidatura.setStatusCandidatura(request.getStatus());
        candidatura.setFeedback(request.getFeedback());

        Candidatura salva = candidaturaRepository.save(candidatura);

        if (salva.getCandidato() != null && salva.getVaga() != null) {
            String mensagem = String.format("Sua candidatura para a vaga '%s' foi avaliada: %s.",
                    salva.getVaga().getTitulo(), request.getStatus());
            if (request.getFeedback() != null && !request.getFeedback().isBlank()) {
                mensagem += " Feedback: " + request.getFeedback();
            }
            notificacaoService.notificar(salva.getCandidato(), mensagem);
        }

        return CandidaturaResponse.from(salva);
    }

    private boolean atendeTempoMinimo(Candidatura candidatura, Integer tempoMinimoMeses) {
        if (tempoMinimoMeses == null) {
            return true;
        }
        return candidatura.getCandidato() != null
                && candidatura.getCandidato().getTempoEmpresaMeses() != null
                && candidatura.getCandidato().getTempoEmpresaMeses() >= tempoMinimoMeses;
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + email));
    }

}
