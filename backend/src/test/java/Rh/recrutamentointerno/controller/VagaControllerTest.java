package Rh.recrutamentointerno.controller;

import Rh.recrutamentointerno.dto.vaga.VagaRequest;
import Rh.recrutamentointerno.dto.vaga.VagaResponse;
import Rh.recrutamentointerno.exception.BusinessException;
import Rh.recrutamentointerno.exception.ResourceNotFoundException;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import Rh.recrutamentointerno.security.CustomUserDetailsService;
import Rh.recrutamentointerno.security.JwtAuthFilter;
import Rh.recrutamentointerno.security.JwtService;
import Rh.recrutamentointerno.security.SecurityConfig;
import Rh.recrutamentointerno.services.VagaService;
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
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(VagaController.class)
@Import({SecurityConfig.class, JwtAuthFilter.class})
class VagaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private VagaService vagaService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private VagaResponse vagaResponse() {
        return new VagaResponse(10L, "Desenvolvedor Java Pleno", "Vaga de backend",
                "Java, Spring Boot", StatusVaga.ATIVA, "Usuario Admin", LocalDateTime.now());
    }

    private VagaRequest vagaRequestValida() {
        return new VagaRequest("Desenvolvedor Java Pleno", "Vaga de backend", "Java, Spring Boot", null);
    }

    @Test
    @DisplayName("GET /api/vagas sem autenticação deve retornar 403")
    void listarSemAutenticacao() throws Exception {
        mockMvc.perform(get("/api/vagas"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("GET /api/vagas autenticado deve retornar 200 com a lista")
    void listarAutenticado() throws Exception {
        when(vagaService.listar(null)).thenReturn(List.of(vagaResponse()));

        mockMvc.perform(get("/api/vagas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].titulo").value("Desenvolvedor Java Pleno"));
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("GET /api/vagas?status=ATIVA deve repassar o filtro ao service")
    void listarComFiltro() throws Exception {
        when(vagaService.listar(StatusVaga.ATIVA)).thenReturn(List.of(vagaResponse()));

        mockMvc.perform(get("/api/vagas").param("status", "ATIVA"))
                .andExpect(status().isOk());

        verify(vagaService).listar(StatusVaga.ATIVA);
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("GET /api/vagas/{id} inexistente deve retornar 404")
    void buscarPorIdInexistente() throws Exception {
        when(vagaService.buscarPorId(99L)).thenThrow(new ResourceNotFoundException("Vaga não encontrada: 99"));

        mockMvc.perform(get("/api/vagas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Vaga não encontrada: 99"));
    }

    @Test
    @WithMockUser(username = "admin@empresa.com", roles = "ADMIN")
    @DisplayName("POST /api/vagas como ADMIN deve retornar 201")
    void criarComoAdmin() throws Exception {
        when(vagaService.criar(any(VagaRequest.class), eq("admin@empresa.com"))).thenReturn(vagaResponse());

        mockMvc.perform(post("/api/vagas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vagaRequestValida())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("POST /api/vagas como COLABORADOR deve retornar 403")
    void criarComoColaborador() throws Exception {
        mockMvc.perform(post("/api/vagas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vagaRequestValida())))
                .andExpect(status().isForbidden());

        verify(vagaService, never()).criar(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("POST /api/vagas com corpo inválido deve retornar 400 com os campos")
    void criarComCorpoInvalido() throws Exception {
        VagaRequest invalida = new VagaRequest("", "", "", null);

        mockMvc.perform(post("/api/vagas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalida)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.titulo").exists())
                .andExpect(jsonPath("$.errors.descricao").exists())
                .andExpect(jsonPath("$.errors.requisitos").exists());

        verify(vagaService, never()).criar(any(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("PUT /api/vagas/{id} como ADMIN deve retornar 200")
    void atualizarComoAdmin() throws Exception {
        when(vagaService.atualizar(eq(10L), any(VagaRequest.class))).thenReturn(vagaResponse());

        mockMvc.perform(put("/api/vagas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vagaRequestValida())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("PUT /api/vagas/{id} como COLABORADOR deve retornar 403")
    void atualizarComoColaborador() throws Exception {
        mockMvc.perform(put("/api/vagas/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(vagaRequestValida())))
                .andExpect(status().isForbidden());

        verify(vagaService, never()).atualizar(anyLong(), any());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /api/vagas/{id} como ADMIN deve retornar 204")
    void excluirComoAdmin() throws Exception {
        mockMvc.perform(delete("/api/vagas/10"))
                .andExpect(status().isNoContent());

        verify(vagaService).excluir(10L);
    }

    @Test
    @WithMockUser(roles = "COLABORADOR")
    @DisplayName("DELETE /api/vagas/{id} como COLABORADOR deve retornar 403")
    void excluirComoColaborador() throws Exception {
        mockMvc.perform(delete("/api/vagas/10"))
                .andExpect(status().isForbidden());

        verify(vagaService, never()).excluir(anyLong());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    @DisplayName("DELETE /api/vagas/{id} com candidaturas deve retornar 409")
    void excluirComCandidaturas() throws Exception {
        doThrow(new BusinessException("A vaga possui candidaturas e não pode ser excluída."))
                .when(vagaService).excluir(10L);

        mockMvc.perform(delete("/api/vagas/10"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("A vaga possui candidaturas e não pode ser excluída."));
    }

}
