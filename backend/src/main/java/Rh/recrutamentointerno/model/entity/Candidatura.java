package Rh.recrutamentointerno.model.entity;

import Rh.recrutamentointerno.model.enums.StatusCandidatura;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "candidatura")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "candidato_id")
    private Usuario candidato;

    @ManyToOne
    @JoinColumn(name = "vaga_id")
    private Vaga vaga;

    @Enumerated(EnumType.STRING)
    private StatusCandidatura statusCandidatura;

    private String feedback;

    private LocalDateTime candidaturaEm;

    @PrePersist
    void prePersist(){
        candidaturaEm = LocalDateTime.now();
    }

}
