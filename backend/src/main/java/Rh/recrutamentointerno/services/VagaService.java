package Rh.recrutamentointerno.services;

import Rh.recrutamentointerno.dto.vaga.VagaRequest;
import Rh.recrutamentointerno.dto.vaga.VagaResponse;
import Rh.recrutamentointerno.exception.BusinessException;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import Rh.recrutamentointerno.repository.CandidaturaRepository;
import Rh.recrutamentointerno.repository.UsuarioRepository;
import Rh.recrutamentointerno.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class VagaService {

    private final VagaRepository vagaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CandidaturaRepository candidaturaRepository;

    public VagaService(VagaRepository vagaRepository,
                       UsuarioRepository usuarioRepository,
                       CandidaturaRepository candidaturaRepository) {
        this.vagaRepository = vagaRepository;
        this.usuarioRepository = usuarioRepository;
        this.candidaturaRepository = candidaturaRepository;
    }

    @Transactional(readOnly = true)
    public List<VagaResponse> listar(StatusVaga status) {
        List<Vaga> vagas = status != null
                ? vagaRepository.findByStatus(status)
                : vagaRepository.findAll();
        return vagas.stream().map(VagaResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public VagaResponse buscarPorId(Long id) {
        return VagaResponse.from(buscarVaga(id));
    }

    @Transactional
    public VagaResponse criar(VagaRequest request, String emailCriador) {
        Usuario criador = usuarioRepository.findByEmail(emailCriador)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + emailCriador));

        Vaga vaga = new Vaga();
        vaga.setTitulo(request.getTitulo());
        vaga.setDescricao(request.getDescricao());
        vaga.setRequisitos(request.getRequisitos());
        vaga.setStatus(request.getStatus() != null ? request.getStatus() : StatusVaga.ATIVA);
        vaga.setCriadoPor(criador);

        return VagaResponse.from(vagaRepository.save(vaga));
    }

    @Transactional
    public VagaResponse atualizar(Long id, VagaRequest request) {
        Vaga vaga = buscarVaga(id);

        vaga.setTitulo(request.getTitulo());
        vaga.setDescricao(request.getDescricao());
        vaga.setRequisitos(request.getRequisitos());
        if (request.getStatus() != null) {
            vaga.setStatus(request.getStatus());
        }

        return VagaResponse.from(vagaRepository.save(vaga));
    }

    @Transactional
    public void excluir(Long id) {
        Vaga vaga = buscarVaga(id);

        if (candidaturaRepository.existsByVagaId(vaga.getId())) {
            throw new BusinessException(
                    "A vaga possui candidaturas e não pode ser excluída. Considere alterar o status para FINALIZADA.");
        }

        vagaRepository.delete(vaga);
    }

    private Vaga buscarVaga(Long id) {
        return vagaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vaga não encontrada: " + id));
    }

}
