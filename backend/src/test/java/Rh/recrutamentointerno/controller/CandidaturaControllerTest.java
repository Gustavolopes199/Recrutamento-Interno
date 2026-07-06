package Rh.recrutamentointerno.controller;

import Rh.recrutamentointerno.dto.candidatura.AvaliacaoRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaResponse;
import Rh.recrutamentointerno.exception.BusinessException;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.enums.StatusCandidatura;
import Rh.recrutamentointerno.security.CustomUserDetailsService;
import Rh.recrutamentointerno.security.JwtAuthFilter;
import Rh.recrutamentointerno.security.JwtService;
import Rh.recrutamentointerno.security.SecurityConfig;
import Rh.recrutamentointerno.services.CandidaturaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CandidaturaController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
class CandidaturaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CandidaturaService candidaturaService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private CandidaturaResponse candidaturaResponse() {
        return new CandidaturaResponse(100L, 10L, "Desenvolvedor Java Pleno",
                "João Silva", 6, StatusCandidatura.PENDENTE, null, LocalDateTime.now());
    }

    @Test
    @DisplayName("POST /api/candidaturas sem autenticação deve retornar 403")
    void candidatarSemAutenticacao() throws Exception {
        mockMvc.perform(post("/api/candidaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CandidaturaRequest(10L))))
                .andExpect(status().isForbidden());

        verify(candidaturaService, never()).candidatar(any(), any());
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("POST /api/candidaturas autenticado deve retornar 201")
    void candidatarAutenticado() throws Exception {
        when(candidaturaService.candidatar(any(CandidaturaRequest.class), eq("joao@empresa.com")))
                .thenReturn(candidaturaResponse());

        mockMvc.perform(post("/api/candidaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CandidaturaRequest(10L))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.vagaTitulo").value("Desenvolvedor Java Pleno"))
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("POST /api/candidaturas sem vagaId deve retornar 400")
    void candidatarSemVagaId() throws Exception {
        mockMvc.perform(post("/api/candidaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CandidaturaRequest(null))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.vagaId").exists());

        verify(candidaturaService, never()).candidatar(any(), any());
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("POST /api/candidaturas duplicada deve retornar 409")
    void candidatarDuplicado() throws Exception {
        when(candidaturaService.candidatar(any(CandidaturaRequest.class), eq("joao@empresa.com")))
                .thenThrow(new BusinessException("Você já se candidatou a esta vaga."));

        mockMvc.perform(post("/api/candidaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CandidaturaRequest(10L))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Você já se candidatou a esta vaga."));
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("POST /api/candidaturas para vaga inexistente deve retornar 404")
    void candidatarVagaInexistente() throws Exception {
        when(candidaturaService.candidatar(any(CandidaturaRequest.class), eq("joao@empresa.com")))
                .thenThrow(new ResourceNotFoundException("Vaga não encontrada: 99"));

        mockMvc.perform(post("/api/candidaturas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CandidaturaRequest(99L))))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "joao@empresa.com", roles = "COLABORADOR")
    @DisplayName("GET /api/candidaturas/minhas deve retornar as candidaturas do usuário")
    void listarMinhas() throws Exception {
        when(candidaturaService.listarMinhas("joao@empresa.com")).thenReturn(List.of(candidaturaResponse()));

        mockMvc.perform(get("/api/candidaturas/minhas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100))
                .andExpect(jsonPath("$[0].candidatoNome").value("João Silva"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /api/candidaturas/vaga/{id} como ADMIN deve retornar 200")
    void listarPorVagaComoAdmin() throws Exception {
        when(candidaturaService.listarPorVaga(10L, null)).thenReturn(List.of(candidaturaResponse()));

        mockMvc.perform(get("/api/candidaturas/vaga/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vagaId").value(10));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("GET /api/candidaturas/vaga/{id}?tempoMinimoMeses deve repassar o filtro")
    void listarPorVagaComFiltroDeTempo() throws Exception {
        when(candidaturaService.listarPorVaga(10L, 12)).thenReturn(List.of());

        mockMvc.perform(get("/api/candidaturas/vaga/10").param("tempoMinimoMeses", "12"))
                .andExpect(status().isOk());

        verify(candidaturaService).listarPorVaga(10L, 12);
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("GET /api/candidaturas/vaga/{id} como COLABORADOR deve retornar 403")
    void listarPorVagaComoColaborador() throws Exception {
        mockMvc.perform(get("/api/candidaturas/vaga/10"))
                .andExpect(status().isForbidden());

        verify(candidaturaService, never()).listarPorVaga(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PATCH /api/candidaturas/{id}/avaliar como ADMIN deve retornar 200")
    void avaliarComoAdmin() throws Exception {
        CandidaturaResponse avaliada = new CandidaturaResponse(100L, 10L, "Desenvolvedor Java Pleno",
                "João Silva", 6, StatusCandidatura.APROVADO, "Parabéns!", LocalDateTime.now());
        when(candidaturaService.avaliar(eq(100L), any(AvaliacaoRequest.class))).thenReturn(avaliada);

        mockMvc.perform(patch("/api/candidaturas/100/avaliar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AvaliacaoRequest(StatusCandidatura.APROVADO, "Parabéns!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APROVADO"))
                .andExpect(jsonPath("$.feedback").value("Parabéns!"));
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("PATCH /api/candidaturas/{id}/avaliar como COLABORADOR deve retornar 403")
    void avaliarComoColaborador() throws Exception {
        mockMvc.perform(patch("/api/candidaturas/100/avaliar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AvaliacaoRequest(StatusCandidatura.APROVADO, null))))
                .andExpect(status().isForbidden());

        verify(candidaturaService, never()).avaliar(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PATCH /api/candidaturas/{id}/avaliar sem status deve retornar 400")
    void avaliarSemStatus() throws Exception {
        mockMvc.perform(patch("/api/candidaturas/100/avaliar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AvaliacaoRequest(null, "Feedback"))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.status").exists());

        verify(candidaturaService, never()).avaliar(anyLong(), any());
    }

}
