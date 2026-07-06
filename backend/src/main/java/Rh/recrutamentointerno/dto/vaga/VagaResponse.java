package Rh.recrutamentointerno.dto.vaga;

import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VagaResponse {

    private Long id;

    private String titulo;

    private String descricao;

    private String requisitos;

    private StatusVaga status;

    private String criadoPor;

    private LocalDateTime criadoEm;

    public static VagaResponse from(Vaga vaga) {
        return new VagaResponse(
                vaga.getId(),
                vaga.getTitulo(),
                vaga.getDescricao(),
                vaga.getRequisitos(),
                vaga.getStatus(),
                vaga.getCriadoPor() != null ? vaga.getCriadoPor().getNome() : null,
                vaga.getCriadoEm()
        );
    }

}
