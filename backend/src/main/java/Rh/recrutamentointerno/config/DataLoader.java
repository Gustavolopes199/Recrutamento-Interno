package Rh.recrutamentointerno.config;

import Rh.recrutamentointerno.model.entity.Usuario;
import Rh.recrutamentointerno.model.entity.Vaga;
import Rh.recrutamentointerno.model.enums.Roles;
import Rh.recrutamentointerno.model.enums.StatusVaga;
import Rh.recrutamentointerno.repository.UsuarioRepository;
import Rh.recrutamentointerno.repository.VagaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {
    @Bean
    CommandLineRunner init(UsuarioRepository usuarioRepository,
                           VagaRepository vagaRepository,
                           PasswordEncoder passwordEncoder) {
        return args -> {

            if (usuarioRepository.count() > 0) {
                return;
            }

            Usuario admin = new Usuario();
            admin.setNome("Usuario Admin");
            admin.setEmail("admin@empresa.com");
            admin.setSenha(passwordEncoder.encode("admin123"));
            admin.setRole(Roles.ADMIN);
            admin.setTempoEmpresaMeses(24);
            usuarioRepository.save(admin);

            Usuario colaborador = new Usuario();
            colaborador.setNome("João Silva");
            colaborador.setEmail("joao@empresa.com");
            colaborador.setSenha(passwordEncoder.encode("colab123"));
            colaborador.setRole(Roles.COLABORADOR);
            colaborador.setTempoEmpresaMeses(6);
            usuarioRepository.save(colaborador);

            Vaga vaga1 = new Vaga();
            vaga1.setTitulo("Desenvolvedor Java Pleno");
            vaga1.setDescricao("Vaga interna para atuar no time de backend com Spring Boot.");
            vaga1.setRequisitos("Java, Spring Boot, SQL, Git");
            vaga1.setStatus(StatusVaga.ATIVA);
            vaga1.setCriadoPor(admin);
            vagaRepository.save(vaga1);

            Vaga vaga2 = new Vaga();
            vaga2.setTitulo("Analista de QA");
            vaga2.setDescricao("Responsável por garantir a qualidade dos sistemas internos.");
            vaga2.setRequisitos("Testes manuais e automatizados, SQL");
            vaga2.setStatus(StatusVaga.INATIVA);
            vaga2.setCriadoPor(admin);
            vagaRepository.save(vaga2);

            Vaga vaga3 = new Vaga();
            vaga3.setTitulo("DevOps Engineer");
            vaga3.setDescricao("Vaga para automação de deploy e infraestrutura.");
            vaga3.setRequisitos("Docker, CI/CD, Linux");
            vaga3.setStatus(StatusVaga.FINALIZADA);
            vaga3.setCriadoPor(admin);
            vagaRepository.save(vaga3);

        };
    }
}
