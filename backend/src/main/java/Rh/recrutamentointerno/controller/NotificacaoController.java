package Rh.recrutamentointerno.controller;

import Rh.recrutamentointerno.dto.notificacao.NotificacaoResponse;
import Rh.recrutamentointerno.services.NotificacaoService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notificacoes")
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    public NotificacaoController(NotificacaoService notificacaoService) {
        this.notificacaoService = notificacaoService;
    }

    @GetMapping
    public List<NotificacaoResponse> listarMinhas(Authentication authentication) {
        return notificacaoService.listarMinhas(authentication.getName());
    }

    @GetMapping("/nao-lidas/count")
    public Map<String, Long> contarNaoLidas(Authentication authentication) {
        return Map.of("total", notificacaoService.contarNaoLidas(authentication.getName()));
    }

    @PatchMapping("/{id}/lida")
    public NotificacaoResponse marcarComoLida(@PathVariable Long id, Authentication authentication) {
        return notificacaoService.marcarComoLida(id, authentication.getName());
    }

}
