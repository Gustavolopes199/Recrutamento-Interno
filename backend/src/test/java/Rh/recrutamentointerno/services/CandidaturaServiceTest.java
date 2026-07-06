package Rh.recrutamentointerno.services;

import Rh.recrutamentointerno.dto.candidatura.AvaliacaoRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaResponse;
import Rh.recrutamentointerno.exception.BusinessException;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.entity.Candidatura;
import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.Roles;
import Rh.recrutamentointerno.model.enums.StatusCandidatura;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import Rh.recrutamentointerno.repository.CandidaturaRepository;
import Rh.recrutamentointerno.repository.UsuarioRepository;
import Rh.recrutamentointerno.repository.VagaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CandidaturaServiceTest {

    @Mock
    private CandidaturaRepository candidaturaRepository;

    @Mock
    private VagaRepository vagaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private NotificacaoService notificacaoService;

    @InjectMocks
    private CandidaturaService candidaturaService;

    private Usuario admin;
    private Usuario colaborador;
    private Vaga vaga;

    @BeforeEach
    void setUp() {
        admin = new Usuario();
        admin.setId(1L);
        admin.setNome("Usuario Admin");
        admin.setEmail("admin@empresa.com");
        admin.setRole(Roles.ADMIN);

        colaborador = new Usuario();
        colaborador.setId(2L);
        colaborador.setNome("João Silva");
        colaborador.setEmail("joao@empresa.com");
        colaborador.setRole(Roles.COLABORADOR);
        colaborador.setTempoEmpresaMeses(6);

        vaga = new Vaga();
        vaga.setId(10L);
        vaga.setTitulo("Desenvolvedor Java Pleno");
        vaga.setDescricao("Vaga de backend");
        vaga.setRequisitos("Java, Spring Boot");
        vaga.setStatus(StatusVaga.ATIVA);
        vaga.setCriadoPor(admin);
    }

    @Test
    @DisplayName("candidatar deve salvar com status PENDENTE e vincular candidato e vaga")
    void candidatarComSucesso() {
        CandidaturaRequest request = new CandidaturaRequest(10L);
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.existsByCandidatoIdAndVagaId(2L, 10L)).thenReturn(false);
        when(candidaturaRepository.save(any(Candidatura.class))).thenAnswer(inv -> inv.getArgument(0));

        CandidaturaResponse resultado = candidaturaService.candidatar(request, "joao@empresa.com");

        ArgumentCaptor<Candidatura> captor = ArgumentCaptor.forClass(Candidatura.class);
        verify(candidaturaRepository).save(captor.capture());
        assertThat(captor.getValue().getStatusCandidatura()).isEqualTo(StatusCandidatura.PENDENTE);
        assertThat(captor.getValue().getCandidato()).isEqualTo(colaborador);
        assertThat(captor.getValue().getVaga()).isEqualTo(vaga);
        assertThat(resultado.getVagaTitulo()).isEqualTo("Desenvolvedor Java Pleno");
        assertThat(resultado.getCandidatoNome()).isEqualTo("João Silva");
    }

    @Test
    @DisplayName("candidatar deve notificar o responsável pela vaga e o candidato")
    void candidatarDeveNotificarResponsavelECandidato() {
        CandidaturaRequest request = new CandidaturaRequest(10L);
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.existsByCandidatoIdAndVagaId(2L, 10L)).thenReturn(false);
        when(candidaturaRepository.save(any(Candidatura.class))).thenAnswer(inv -> inv.getArgument(0));

        candidaturaService.candidatar(request, "joao@empresa.com");

        verify(notificacaoService).notificar(eq(admin), contains("João Silva"));
        verify(notificacaoService).notificar(eq(colaborador), contains("registrada com sucesso"));
    }

    @Test
    @DisplayName("candidatar deve notificar apenas o candidato quando a vaga não tiver responsável")
    void candidatarVagaSemResponsavel() {
        vaga.setCriadoPor(null);
        CandidaturaRequest request = new CandidaturaRequest(10L);
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.existsByCandidatoIdAndVagaId(2L, 10L)).thenReturn(false);
        when(candidaturaRepository.save(any(Candidatura.class))).thenAnswer(inv -> inv.getArgument(0));

        candidaturaService.candidatar(request, "joao@empresa.com");

        verify(notificacaoService).notificar(eq(colaborador), anyString());
        verify(notificacaoService, never()).notificar(eq(admin), anyString());
    }

    @Test
    @DisplayName("candidatar deve lançar exceção quando o candidato não existir")
    void candidatarComCandidatoInexistente() {
        CandidaturaRequest request = new CandidaturaRequest(10L);
        when(usuarioRepository.findByEmail("fantasma@empresa.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> candidaturaService.candidatar(request, "fantasma@empresa.com"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(candidaturaRepository, never()).save(any());
    }

    @Test
    @DisplayName("candidatar deve lançar exceção quando a vaga não existir")
    void candidatarComVagaInexistente() {
        CandidaturaRequest request = new CandidaturaRequest(99L);
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(vagaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> candidaturaService.candidatar(request, "joao@empresa.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(candidaturaRepository, never()).save(any());
    }

    @Test
    @DisplayName("candidatar deve lançar exceção de negócio quando a vaga não estiver ativa")
    void candidatarComVagaInativa() {
        vaga.setStatus(StatusVaga.FINALIZADA);
        CandidaturaRequest request = new CandidaturaRequest(10L);
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));

        assertThatThrownBy(() -> candidaturaService.candidatar(request, "joao@empresa.com"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não está ativa");
        verify(candidaturaRepository, never()).save(any());
        verify(notificacaoService, never()).notificar(any(), anyString());
    }

    @Test
    @DisplayName("candidatar deve lançar exceção de negócio quando já houver candidatura do usuário")
    void candidatarDuplicado() {
        CandidaturaRequest request = new CandidaturaRequest(10L);
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.existsByCandidatoIdAndVagaId(2L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> candidaturaService.candidatar(request, "joao@empresa.com"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("já se candidatou");
        verify(candidaturaRepository, never()).save(any());
        verify(notificacaoService, never()).notificar(any(), anyString());
    }

    @Test
    @DisplayName("listarMinhas deve retornar as candidaturas do usuário autenticado")
    void listarMinhas() {
        Candidatura candidatura = new Candidatura();
        candidatura.setId(100L);
        candidatura.setCandidato(colaborador);
        candidatura.setVaga(vaga);
        candidatura.setStatusCandidatura(StatusCandidatura.PENDENTE);

        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(colaborador));
        when(candidaturaRepository.findByCandidatoId(2L)).thenReturn(List.of(candidatura));

        List<CandidaturaResponse> resultado = candidaturaService.listarMinhas("joao@empresa.com");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getId()).isEqualTo(100L);
        assertThat(resultado.get(0).getVagaId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("listarMinhas deve lançar exceção quando o usuário não existir")
    void listarMinhasComUsuarioInexistente() {
        when(usuarioRepository.findByEmail("fantasma@empresa.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> candidaturaService.listarMinhas("fantasma@empresa.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("listarPorVaga deve retornar as candidaturas da vaga")
    void listarPorVaga() {
        Candidatura candidatura = new Candidatura();
        candidatura.setId(100L);
        candidatura.setCandidato(colaborador);
        candidatura.setVaga(vaga);
        candidatura.setStatusCandidatura(StatusCandidatura.PENDENTE);

        when(vagaRepository.existsById(10L)).thenReturn(true);
        when(candidaturaRepository.findByVagaId(10L)).thenReturn(List.of(candidatura));

        List<CandidaturaResponse> resultado = candidaturaService.listarPorVaga(10L, null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCandidatoNome()).isEqualTo("João Silva");
        assertThat(resultado.get(0).getTempoEmpresaMeses()).isEqualTo(6);
    }

    @Test
    @DisplayName("listarPorVaga deve lançar exceção quando a vaga não existir")
    void listarPorVagaInexistente() {
        when(vagaRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> candidaturaService.listarPorVaga(99L, null))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(candidaturaRepository, never()).findByVagaId(any());
    }

    @Test
    @DisplayName("listarPorVaga deve filtrar candidatos pelo tempo mínimo de empresa")
    void listarPorVagaComFiltroDeTempo() {
        Usuario veterano = new Usuario();
        veterano.setId(3L);
        veterano.setNome("Maria Souza");
        veterano.setEmail("maria@empresa.com");
        veterano.setRole(Roles.COLABORADOR);
        veterano.setTempoEmpresaMeses(24);

        Usuario semTempo = new Usuario();
        semTempo.setId(4L);
        semTempo.setNome("Pedro Costa");
        semTempo.setEmail("pedro@empresa.com");
        semTempo.setRole(Roles.COLABORADOR);

        Candidatura c1 = new Candidatura();
        c1.setId(100L);
        c1.setCandidato(colaborador);
        c1.setVaga(vaga);

        Candidatura c2 = new Candidatura();
        c2.setId(101L);
        c2.setCandidato(veterano);
        c2.setVaga(vaga);

        Candidatura c3 = new Candidatura();
        c3.setId(102L);
        c3.setCandidato(semTempo);
        c3.setVaga(vaga);

        when(vagaRepository.existsById(10L)).thenReturn(true);
        when(candidaturaRepository.findByVagaId(10L)).thenReturn(List.of(c1, c2, c3));

        List<CandidaturaResponse> resultado = candidaturaService.listarPorVaga(10L, 12);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getCandidatoNome()).isEqualTo("Maria Souza");
    }

    @Test
    @DisplayName("avaliar deve atualizar status e feedback e notificar o candidato")
    void avaliarComSucesso() {
        Candidatura candidatura = new Candidatura();
        candidatura.setId(100L);
        candidatura.setCandidato(colaborador);
        candidatura.setVaga(vaga);
        candidatura.setStatusCandidatura(StatusCandidatura.PENDENTE);

        AvaliacaoRequest request = new AvaliacaoRequest(StatusCandidatura.APROVADO, "Parabéns, perfil aderente.");
        when(candidaturaRepository.findById(100L)).thenReturn(Optional.of(candidatura));
        when(candidaturaRepository.save(any(Candidatura.class))).thenAnswer(inv -> inv.getArgument(0));

        CandidaturaResponse resultado = candidaturaService.avaliar(100L, request);

        assertThat(resultado.getStatus()).isEqualTo(StatusCandidatura.APROVADO);
        assertThat(resultado.getFeedback()).isEqualTo("Parabéns, perfil aderente.");
        verify(notificacaoService).notificar(eq(colaborador), contains("APROVADO"));
        verify(notificacaoService).notificar(eq(colaborador), contains("Parabéns, perfil aderente."));
    }

    @Test
    @DisplayName("avaliar sem feedback deve notificar apenas o status")
    void avaliarSemFeedback() {
        Candidatura candidatura = new Candidatura();
        candidatura.setId(100L);
        candidatura.setCandidato(colaborador);
        candidatura.setVaga(vaga);
        candidatura.setStatusCandidatura(StatusCandidatura.PENDENTE);

        AvaliacaoRequest request = new AvaliacaoRequest(StatusCandidatura.ANALISE, null);
        when(candidaturaRepository.findById(100L)).thenReturn(Optional.of(candidatura));
        when(candidaturaRepository.save(any(Candidatura.class))).thenAnswer(inv -> inv.getArgument(0));

        candidaturaService.avaliar(100L, request);

        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(notificacaoService).notificar(eq(colaborador), captor.capture());
        assertThat(captor.getValue()).contains("ANALISE").doesNotContain("Feedback:");
    }

    @Test
    @DisplayName("avaliar deve rejeitar retorno do status para PENDENTE")
    void avaliarComStatusPendente() {
        Candidatura candidatura = new Candidatura();
        candidatura.setId(100L);
        candidatura.setCandidato(colaborador);
        candidatura.setVaga(vaga);
        candidatura.setStatusCandidatura(StatusCandidatura.ANALISE);

        AvaliacaoRequest request = new AvaliacaoRequest(StatusCandidatura.PENDENTE, null);
        when(candidaturaRepository.findById(100L)).thenReturn(Optional.of(candidatura));

        assertThatThrownBy(() -> candidaturaService.avaliar(100L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("PENDENTE");
        verify(candidaturaRepository, never()).save(any());
        verify(notificacaoService, never()).notificar(any(), anyString());
    }

    @Test
    @DisplayName("avaliar deve lançar exceção quando a candidatura não existir")
    void avaliarCandidaturaInexistente() {
        AvaliacaoRequest request = new AvaliacaoRequest(StatusCandidatura.APROVADO, null);
        when(candidaturaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> candidaturaService.avaliar(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(candidaturaRepository, never()).save(any());
    }

}
