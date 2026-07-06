package Rh.recrutamentointerno.repository;

import Rh.recrutamentointerno.model.entity.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    boolean existsByVagaId(Long vagaId);

    boolean existsByCandidatoIdAndVagaId(Long candidatoId, Long vagaId);

    List<Candidatura> findByCandidatoId(Long candidatoId);

    List<Candidatura> findByVagaId(Long vagaId);

}
