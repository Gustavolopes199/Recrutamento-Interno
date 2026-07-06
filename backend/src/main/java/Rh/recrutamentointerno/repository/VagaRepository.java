package Rh.recrutamentointerno.repository;

import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    List<Vaga> findByStatus(StatusVaga status);

}
