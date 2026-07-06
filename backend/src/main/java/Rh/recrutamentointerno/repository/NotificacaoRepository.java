package Rh.recrutamentointerno.repository;

import Rh.recrutamentointerno.model.entity.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Long> {

    List<Notificacao> findByDestinatarioIdOrderByEnviadaEmDesc(Long destinatarioId);

    long countByDestinatarioIdAndLidaFalse(Long destinatarioId);

}
