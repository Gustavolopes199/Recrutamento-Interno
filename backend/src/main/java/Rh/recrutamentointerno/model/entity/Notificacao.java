package Rh.recrutamentointerno.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Table(name = "notificacao")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "destinatario_id")
    private Usuario destinatario;

    private String mensagem;

    @Column(nullable = false)
    private boolean lida = false;

    private LocalDateTime enviadaEm;

    @PrePersist
    void prePersist(){
        enviadaEm = LocalDateTime.now();
    }

}
