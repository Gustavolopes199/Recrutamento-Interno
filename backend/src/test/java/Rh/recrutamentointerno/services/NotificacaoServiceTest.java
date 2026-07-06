package Rh.recrutamentointerno.services;

import Rh.recrutamentointerno.dto.notificacao.NotificacaoResponse;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.entity.Notificacao;
import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.model.enums.Roles;
import Rh.recrutamentointerno.repository.NotificacaoRepository;
import Rh.recrutamentointerno.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificacaoServiceTest {

    @Mock
    private NotificacaoRepository notificacaoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private NotificacaoService notificacaoService;

    private Usuario usuario;
    private Usuario outroUsuario;
    private Notificacao notificacao;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("João Silva");
        usuario.setEmail("joao@empresa.com");
        usuario.setRole(Roles.COLABORADOR);

        outroUsuario = new Usuario();
        outroUsuario.setId(2L);
        outroUsuario.setNome("Maria Souza");
        outroUsuario.setEmail("maria@empresa.com");
        outroUsuario.setRole(Roles.COLABORADOR);

        notificacao = new Notificacao();
        notificacao.setId(50L);
        notificacao.setDestinatario(usuario);
        notificacao.setMensagem("Sua candidatura foi registrada com sucesso.");
    }

    @Test
    @DisplayName("notificar deve salvar a notificação como não lida para o destinatário")
    void notificarDeveSalvarNaoLida() {
        notificacaoService.notificar(usuario, "Mensagem de teste");

        ArgumentCaptor<Notificacao> captor = ArgumentCaptor.forClass(Notificacao.class);
        verify(notificacaoRepository).save(captor.capture());
        assertThat(captor.getValue().getDestinatario()).isEqualTo(usuario);
        assertThat(captor.getValue().getMensagem()).isEqualTo("Mensagem de teste");
        assertThat(captor.getValue().isLida()).isFalse();
    }

    @Test
    @DisplayName("listarMinhas deve retornar as notificações do usuário")
    void listarMinhas() {
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(usuario));
        when(notificacaoRepository.findByDestinatarioIdOrderByEnviadaEmDesc(1L))
                .thenReturn(List.of(notificacao));

        List<NotificacaoResponse> resultado = notificacaoService.listarMinhas("joao@empresa.com");

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).getId()).isEqualTo(50L);
        assertThat(resultado.get(0).isLida()).isFalse();
    }

    @Test
    @DisplayName("listarMinhas deve lançar exceção quando o usuário não existir")
    void listarMinhasComUsuarioInexistente() {
        when(usuarioRepository.findByEmail("fantasma@empresa.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificacaoService.listarMinhas("fantasma@empresa.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("contarNaoLidas deve delegar a contagem ao repositório")
    void contarNaoLidas() {
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(usuario));
        when(notificacaoRepository.countByDestinatarioIdAndLidaFalse(1L)).thenReturn(3L);

        long resultado = notificacaoService.contarNaoLidas("joao@empresa.com");

        assertThat(resultado).isEqualTo(3L);
    }

    @Test
    @DisplayName("marcarComoLida deve atualizar a notificação do próprio usuário")
    void marcarComoLida() {
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(usuario));
        when(notificacaoRepository.findById(50L)).thenReturn(Optional.of(notificacao));
        when(notificacaoRepository.save(any(Notificacao.class))).thenAnswer(inv -> inv.getArgument(0));

        NotificacaoResponse resultado = notificacaoService.marcarComoLida(50L, "joao@empresa.com");

        assertThat(resultado.isLida()).isTrue();
        verify(notificacaoRepository).save(notificacao);
    }

    @Test
    @DisplayName("marcarComoLida deve lançar exceção quando a notificação não existir")
    void marcarComoLidaInexistente() {
        when(usuarioRepository.findByEmail("joao@empresa.com")).thenReturn(Optional.of(usuario));
        when(notificacaoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificacaoService.marcarComoLida(99L, "joao@empresa.com"))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(notificacaoRepository, never()).save(any());
    }

    @Test
    @DisplayName("marcarComoLida deve negar acesso a notificação de outro usuário")
    void marcarComoLidaDeOutroUsuario() {
        when(usuarioRepository.findByEmail("maria@empresa.com")).thenReturn(Optional.of(outroUsuario));
        when(notificacaoRepository.findById(50L)).thenReturn(Optional.of(notificacao));

        assertThatThrownBy(() -> notificacaoService.marcarComoLida(50L, "maria@empresa.com"))
                .isInstanceOf(AccessDeniedException.class);
        verify(notificacaoRepository, never()).save(any());
    }

}
