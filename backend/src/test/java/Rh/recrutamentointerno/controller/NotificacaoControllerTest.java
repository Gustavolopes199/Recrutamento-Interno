package Rh.recrutamentointerno.controller;

import Rh.recrutamentointerno.dto.notificacao.NotificacaoResponse;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.security.CustomUserDetailsService;
import Rh.recrutamentointerno.security.JwtAuthFilter;
import Rh.recrutamentointerno.security.JwtService;
import Rh.recrutamentointerno.security.SecurityConfig;
import Rh.recrutamentointerno.services.NotificacaoService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificacaoController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
class NotificacaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificacaoService notificacaoService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private NotificacaoResponse notificacaoResponse(boolean lida) {
        return new NotificacaoResponse(50L, "Sua candidatura foi registrada com sucesso.",
                lida, LocalDateTime.now());
    }

    @Test
    @DisplayName("GET /api/notificacoes sem autenticação deve retornar 403")
    void listarSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/notificacoes"))
                .andExpect(status().isForbidden());

        verify(notificacaoService, never()).listarMinhas(anyString());
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("GET /api/notificacoes deve retornar as notificações do usuário")
    void listarMinhas() throws Exception {
        when(notificacaoService.listarMinhas("joao@empresa.com"))
                .thenReturn(List.of(notificacaoResponse(false)));

        mockMvc.perform(get("/api/notificacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(50))
                .andExpect(jsonPath("$[0].lida").value(false));
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("GET /api/notificacoes/nao-lidas/count deve retornar o total")
    void contarNaoLidas() throws Exception {
        when(notificacaoService.contarNaoLidas("joao@empresa.com")).thenReturn(3L);

        mockMvc.perform(get("/api/notificacoes/nao-lidas/count"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3));
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("PATCH /api/notificacoes/{id}/lida deve marcar como lida")
    void marcarComoLida() throws Exception {
        when(notificacaoService.marcarComoLida(50L, "joao@empresa.com"))
                .thenReturn(notificacaoResponse(true));

        mockMvc.perform(patch("/api/notificacoes/50/lida"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lida").value(true));
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("PATCH /api/notificacoes/{id}/lida inexistente deve retornar 404")
    void marcarComoLidaInexistente() throws Exception {
        when(notificacaoService.marcarComoLida(99L, "joao@empresa.com"))
                .thenThrow(new ResourceNotFoundException("Notificação não encontrada: 99"));

        mockMvc.perform(patch("/api/notificacoes/99/lida"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Notificação não encontrada: 99"));
    }

    @Test
    @WithMockUser(username = "maria@empresa.com", roles = "COLABORADOR")
    @DisplayName("PATCH /api/notificacoes/{id}/lida de outro usuário deve retornar 403")
    void marcarComoLidaDeOutroUsuario() throws Exception {
        when(notificacaoService.marcarComoLida(50L, "maria@empresa.com"))
                .thenThrow(new AccessDeniedException("A notificação não pertence ao usuário autenticado."));

        mockMvc.perform(patch("/api/notificacoes/50/lida"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Acesso negado"));
    }

}
