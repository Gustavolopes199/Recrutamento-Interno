package Rh.recrutamentointerno.dto.candidatura;

import Rh.recrutamentointerno.model.entity.Candidatura;
import Rh.recrutamentointerno.model.enums.StatusCandidatura;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CandidaturaResponse {

    private Long id;

    private Long vagaId;

    private String vagaTitulo;

    private String candidatoNome;

    private Integer tempoEmpresaMeses;

    private StatusCandidatura status;

    private String feedback;

    private LocalDateTime candidaturaEm;

    public static CandidaturaResponse from(Candidatura candidatura) {
        return new CandidaturaResponse(
                candidatura.getId(),
                candidatura.getVaga() != null ? candidatura.getVaga().getId() : null,
                candidatura.getVaga() != null ? candidatura.getVaga().getTitulo() : null,
                candidatura.getCandidato() != null ? candidatura.getCandidato().getNome() : null,
                candidatura.getCandidato() != null ? candidatura.getCandidato().getTempoEmpresaMeses() : null,
                candidatura.getStatusCandidatura(),
                candidatura.getFeedback(),
                candidatura.getCandidaturaEm()
        );
    }

}
