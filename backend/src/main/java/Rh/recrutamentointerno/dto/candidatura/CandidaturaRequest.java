package Rh.recrutamentointerno.dto.candidatura;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CandidaturaRequest {

    @NotNull(message = "O id da vaga é obrigatório")
    private Long vagaId;

}
