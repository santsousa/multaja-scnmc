package br.edu.ufpi.multaja.identidade.config;

import br.edu.ufpi.multaja.identidade.model.Perfil;
import br.edu.ufpi.multaja.identidade.model.Titularidade;
import br.edu.ufpi.multaja.identidade.model.Unidade;
import br.edu.ufpi.multaja.identidade.model.Usuario;
import br.edu.ufpi.multaja.identidade.repository.TitularidadeRepository;
import br.edu.ufpi.multaja.identidade.repository.UnidadeRepository;
import br.edu.ufpi.multaja.identidade.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.UUID;

@Configuration
public class DataSeeder {

    public static final UUID ADMIN_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID PROP_JOAO_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UUID PROP_MARIA_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");

    public static final UUID UNIDADE_A101_ID = UUID.fromString("aaaa1111-1111-1111-1111-111111111101");
    public static final UUID UNIDADE_B204_ID = UUID.fromString("bbbb2222-2222-2222-2222-222222222204");
    public static final UUID UNIDADE_C302_ID = UUID.fromString("cccc3333-3333-3333-3333-333333333302");

    @Bean
    CommandLineRunner seedIdentidade(UsuarioRepository usuarioRepo,
                                     UnidadeRepository unidadeRepo,
                                     TitularidadeRepository titularidadeRepo) {
        return args -> {
            if (usuarioRepo.count() > 0) {
                return;
            }
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            Usuario admin = usuarioRepo.save(new Usuario(
                    ADMIN_ID, "Síndico Carlos Silva", "admin@multaja.com",
                    encoder.encode("admin123"), Perfil.ADMIN, "Sindico", null, null));

            Usuario joao = usuarioRepo.save(new Usuario(
                    PROP_JOAO_ID, "João Pedro Santos", "joao@multaja.com",
                    encoder.encode("123456"), Perfil.PROPRIETARIO, null, "111.222.333-44", "(86) 99999-1111"));

            Usuario maria = usuarioRepo.save(new Usuario(
                    PROP_MARIA_ID, "Maria Clara Oliveira", "maria@multaja.com",
                    encoder.encode("123456"), Perfil.PROPRIETARIO, null, "555.666.777-88", "(86) 98888-2222"));

            Unidade u101 = unidadeRepo.save(new Unidade(UNIDADE_A101_ID, "Bloco A", "101"));
            Unidade u204 = unidadeRepo.save(new Unidade(UNIDADE_B204_ID, "Bloco B", "204"));
            Unidade u302 = unidadeRepo.save(new Unidade(UNIDADE_C302_ID, "Bloco C", "302"));

            titularidadeRepo.save(new Titularidade(UUID.randomUUID(), joao, u101, LocalDate.of(2024, 1, 10), null));
            titularidadeRepo.save(new Titularidade(UUID.randomUUID(), maria, u204, LocalDate.of(2024, 3, 15), null));
            titularidadeRepo.save(new Titularidade(UUID.randomUUID(), joao, u302, LocalDate.of(2025, 2, 1), null));
        };
    }
}
