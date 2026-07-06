package Rh.recrutamentointerno.services;

import Rh.recrutamentointerno.dto.vaga.VagaRequest;
import Rh.recrutamentointerno.dto.vaga.VagaResponse;
import Rh.recrutamentointerno.exception.BusinessException;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.Roles;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VagaServiceTest {

    @Mock
    private VagaRepository vagaRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private CandidaturaRepository candidaturaRepository;

    @InjectMocks
    private VagaService vagaService;

    private Usuario admin;
    private Vaga vaga;

    @BeforeEach
    void setUp() {
        admin = new Usuario();
        admin.setId(1L);
        admin.setNome("Usuario Admin");
        admin.setEmail("admin@empresa.com");
        admin.setRole(Roles.ADMIN);

        vaga = new Vaga();
        vaga.setId(10L);
        vaga.setTitulo("Desenvolvedor Java Pleno");
        vaga.setDescricao("Vaga de backend");
        vaga.setRequisitos("Java, Spring Boot");
        vaga.setStatus(StatusVaga.ATIVA);
        vaga.setCriadoPor(admin);
    }

    @Test
    @DisplayName("listar sem filtro deve retornar todas as vagas")
    void listarSemFiltro() {
        when(vagaRepository.findAll()).thenReturn(List.of(vaga));

        List<VagaResponse> resultado = vagaService.listar(null);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getTitulo()).isEqualTo("Desenvolvedor Java Pleno");
        verify(vagaRepository).findAll();
        verify(vagaRepository, never()).findByStatus(any());
    }

    @Test
    @DisplayName("listar com status deve filtrar pelo repositório")
    void listarComFiltroDeStatus() {
        when(vagaRepository.findByStatus(StatusVaga.ATIVA)).thenReturn(List.of(vaga));

        List<VagaResponse> resultado = vagaService.listar(StatusVaga.ATIVA);

        assertThat(resultado).hasSize(1);
        verify(vagaRepository).findByStatus(StatusVaga.ATIVA);
        verify(vagaRepository, never()).findAll();
    }

    @Test
    @DisplayName("buscarPorId deve retornar a vaga quando existir")
    void buscarPorIdExistente() {
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));

        VagaResponse resultado = vagaService.buscarPorId(10L);

        assertThat(resultado.getId()).isEqualTo(10L);
        assertThat(resultado.getCriadoPor()).isEqualTo("Usuario Admin");
    }

    @Test
    @DisplayName("buscarPorId deve lançar exceção quando a vaga não existir")
    void buscarPorIdInexistente() {
        when(vagaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vagaService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("criar deve associar o criador e aplicar status ATIVA por padrão")
    void criarComStatusPadrao() {
        VagaRequest request = new VagaRequest("Analista QA", "Descrição", "Testes", null);
        when(usuarioRepository.findByEmail("admin@empresa.com")).thenReturn(Optional.of(admin));
        when(vagaRepository.save(any(Vaga.class))).thenAnswer(inv -> inv.getArgument(0));

        VagaResponse resultado = vagaService.criar(request, "admin@empresa.com");

        ArgumentCaptor<Vaga> captor = ArgumentCaptor.forClass(Vaga.class);
        verify(vagaRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StatusVaga.ATIVA);
        assertThat(captor.getValue().getCriadoPor()).isEqualTo(admin);
        assertThat(resultado.getTitulo()).isEqualTo("Analista QA");
    }

    @Test
    @DisplayName("criar deve respeitar o status informado na requisição")
    void criarComStatusInformado() {
        VagaRequest request = new VagaRequest("Analista QA", "Descrição", "Testes", StatusVaga.PAUSADA);
        when(usuarioRepository.findByEmail("admin@empresa.com")).thenReturn(Optional.of(admin));
        when(vagaRepository.save(any(Vaga.class))).thenAnswer(inv -> inv.getArgument(0));

        VagaResponse resultado = vagaService.criar(request, "admin@empresa.com");

        assertThat(resultado.getStatus()).isEqualTo(StatusVaga.PAUSADA);
    }

    @Test
    @DisplayName("criar deve lançar exceção quando o criador não existir")
    void criarComCriadorInexistente() {
        VagaRequest request = new VagaRequest("Analista QA", "Descrição", "Testes", null);
        when(usuarioRepository.findByEmail("fantasma@empresa.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vagaService.criar(request, "fantasma@empresa.com"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(vagaRepository, never()).save(any());
    }

    @Test
    @DisplayName("atualizar deve aplicar os novos dados e manter o status quando não informado")
    void atualizarMantendoStatus() {
        VagaRequest request = new VagaRequest("Título novo", "Descrição nova", "Requisitos novos", null);
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(vagaRepository.save(any(Vaga.class))).thenAnswer(inv -> inv.getArgument(0));

        VagaResponse resultado = vagaService.atualizar(10L, request);

        assertThat(resultado.getTitulo()).isEqualTo("Título novo");
        assertThat(resultado.getDescricao()).isEqualTo("Descrição nova");
        assertThat(resultado.getRequisitos()).isEqualTo("Requisitos novos");
        assertThat(resultado.getStatus()).isEqualTo(StatusVaga.ATIVA);
    }

    @Test
    @DisplayName("atualizar deve alterar o status quando informado")
    void atualizarComNovoStatus() {
        VagaRequest request = new VagaRequest("Título", "Descrição", "Requisitos", StatusVaga.FINALIZADA);
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(vagaRepository.save(any(Vaga.class))).thenAnswer(inv -> inv.getArgument(0));

        VagaResponse resultado = vagaService.atualizar(10L, request);

        assertThat(resultado.getStatus()).isEqualTo(StatusVaga.FINALIZADA);
    }

    @Test
    @DisplayName("atualizar deve lançar exceção quando a vaga não existir")
    void atualizarInexistente() {
        VagaRequest request = new VagaRequest("Título", "Descrição", "Requisitos", null);
        when(vagaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vagaService.atualizar(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(vagaRepository, never()).save(any());
    }

    @Test
    @DisplayName("excluir deve remover a vaga quando não houver candidaturas")
    void excluirSemCandidaturas() {
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.existsByVagaId(10L)).thenReturn(false);

        vagaService.excluir(10L);

        verify(vagaRepository).delete(vaga);
    }

    @Test
    @DisplayName("excluir deve lançar exceção de negócio quando houver candidaturas")
    void excluirComCandidaturas() {
        when(vagaRepository.findById(10L)).thenReturn(Optional.of(vaga));
        when(candidaturaRepository.existsByVagaId(10L)).thenReturn(true);

        assertThatThrownBy(() -> vagaService.excluir(10L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("candidaturas");
        verify(vagaRepository, never()).delete(any(Vaga.class));
    }

    @Test
    @DisplayName("excluir deve lançar exceção quando a vaga não existir")
    void excluirInexistente() {
        when(vagaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vagaService.excluir(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(vagaRepository, never()).delete(any(Vaga.class));
    }

}
