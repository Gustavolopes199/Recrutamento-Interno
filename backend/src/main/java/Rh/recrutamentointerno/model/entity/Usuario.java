package Rh.recrutamentointerno.model.entity;

import Rh.recrutamentointerno.model.enums.Roles;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "usuario")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Roles role;

    @Column(name = "tempo_empresa_meses")
    private Integer tempoEmpresaMeses;

    private LocalDate dataCriacao;

    @PrePersist
    void prePersist(){
        dataCriacao = LocalDate.now();
    }

}
