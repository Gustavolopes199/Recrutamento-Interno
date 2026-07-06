package Rh.recrutamentointerno.dto.notificacao;

import Rh.recrutamentointerno.model.entity.Notificacao;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NotificacaoResponse {

    private Long id;

    private String mensagem;

    private boolean lida;

    private LocalDateTime enviadaEm;

    public static NotificacaoResponse from(Notificacao notificacao) {
        return new NotificacaoResponse(
                notificacao.getId(),
                notificacao.getMensagem(),
                notificacao.isLida(),
                notificacao.getEnviadaEm()
        );
    }

}
