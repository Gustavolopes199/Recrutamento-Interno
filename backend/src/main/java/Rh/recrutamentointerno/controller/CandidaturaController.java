package Rh.recrutamentointerno.controller;

import Rh.recrutamentointerno.dto.candidatura.AvaliacaoRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaRequest;
import Rh.recrutamentointerno.dto.candidatura.CandidaturaResponse;
import Rh.recrutamentointerno.services.CandidaturaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/candidaturas")
public class CandidaturaController {

    private final CandidaturaService candidaturaService;

    public CandidaturaController(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
    }

    @PostMapping
    public ResponseEntity<CandidaturaResponse> candidatar(@Valid @RequestBody CandidaturaRequest request,
                                                          Authentication authentication) {
        CandidaturaResponse response = candidaturaService.candidatar(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/minhas")
    public List<CandidaturaResponse> listarMinhas(Authentication authentication) {
        return candidaturaService.listarMinhas(authentication.getName());
    }

    @GetMapping("/vaga/{vagaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CandidaturaResponse> listarPorVaga(@PathVariable Long vagaId,
                                                   @RequestParam(required = false) Integer tempoMinimoMeses) {
        return candidaturaService.listarPorVaga(vagaId, tempoMinimoMeses);
    }

    @PatchMapping("/{id}/avaliar")
    @PreAuthorize("hasRole('ADMIN')")
    public CandidaturaResponse avaliar(@PathVariable Long id, @Valid @RequestBody AvaliacaoRequest request) {
        return candidaturaService.avaliar(id, request);
    }

}
