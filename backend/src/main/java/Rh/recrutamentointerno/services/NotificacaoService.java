package Rh.recrutamentointerno.services;

import Rh.recrutamentointerno.dto.notificacao.NotificacaoResponse;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.entity.Notificacao;
import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.repository.NotificacaoRepository;
import Rh.recrutamentointerno.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public NotificacaoService(NotificacaoRepository notificacaoRepository,
                              UsuarioRepository usuarioRepository) {
        this.notificacaoRepository = notificacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public void notificar(Usuario destinatario, String mensagem) {
        Notificacao notificacao = new Notificacao();
        notificacao.setDestinatario(destinatario);
        notificacao.setMensagem(mensagem);
        notificacaoRepository.save(notificacao);
    }

    @Transactional(readOnly = true)
    public List<NotificacaoResponse> listarMinhas(String email) {
        Usuario usuario = buscarUsuario(email);
        return notificacaoRepository.findByDestinatarioIdOrderByEnviadaEmDesc(usuario.getId())
                .stream().map(NotificacaoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long contarNaoLidas(String email) {
        Usuario usuario = buscarUsuario(email);
        return notificacaoRepository.countByDestinatarioIdAndLidaFalse(usuario.getId());
    }

    @Transactional
    public NotificacaoResponse marcarComoLida(Long id, String email) {
        Usuario usuario = buscarUsuario(email);
        Notificacao notificacao = notificacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notificação não encontrada: " + id));

        if (notificacao.getDestinatario() == null
                || !notificacao.getDestinatario().getId().equals(usuario.getId())) {
            throw new AccessDeniedException("A notificação não pertence ao usuário autenticado.");
        }

        notificacao.setLida(true);
        return NotificacaoResponse.from(notificacaoRepository.save(notificacao));
    }

    private Usuario buscarUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + email));
    }

}
