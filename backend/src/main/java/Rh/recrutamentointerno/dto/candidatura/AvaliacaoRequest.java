package Rh.recrutamentointerno.dto.candidatura;

import Rh.recrutamentointerno.model.enums.StatusCandidatura;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AvaliacaoRequest {

    @NotNull(message = "O status da avaliação é obrigatório")
    private StatusCandidatura status;

    @Size(max = 1000, message = "O feedback deve ter no máximo 1000 caracteres")
    private String feedback;

}
