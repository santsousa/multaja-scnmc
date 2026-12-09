package br.edu.ufpi.multaja.identidade.service;

import br.edu.ufpi.multaja.identidade.dto.AuthDtos.*;
import br.edu.ufpi.multaja.identidade.model.Titularidade;
import br.edu.ufpi.multaja.identidade.model.Unidade;
import br.edu.ufpi.multaja.identidade.model.Usuario;
import br.edu.ufpi.multaja.identidade.repository.TitularidadeRepository;
import br.edu.ufpi.multaja.identidade.repository.UnidadeRepository;
import br.edu.ufpi.multaja.identidade.repository.UsuarioRepository;
import br.edu.ufpi.multaja.identidade.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
public class AuthUnidadeService {

    private final UsuarioRepository usuarioRepository;
    private final UnidadeRepository unidadeRepository;
    private final TitularidadeRepository titularidadeRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthUnidadeService(UsuarioRepository usuarioRepository,
                              UnidadeRepository unidadeRepository,
                              TitularidadeRepository titularidadeRepository,
                              JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.unidadeRepository = unidadeRepository;
        this.titularidadeRepository = titularidadeRepository;
        this.jwtService = jwtService;
    }

    public LoginResponse autenticar(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas"));

        if (!passwordEncoder.matches(request.senha(), usuario.getSenhaHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciais inválidas");
        }

        List<UnidadeResponse> unidades = listarUnidadesDoProprietario(usuario.getId());
        List<UUID> unidadeIds = unidades.stream().map(UnidadeResponse::id).toList();
        String token = jwtService.gerarToken(usuario, unidadeIds);

        UsuarioResponse usuarioResp = new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getPerfil().name(),
                usuario.getNivelPermissao(),
                unidades
        );
        return new LoginResponse(token, usuarioResp);
    }

    public List<UnidadeResponse> listarTodasUnidades() {
        return unidadeRepository.findAll().stream()
                .map(this::toUnidadeResponse)
                .toList();
    }

    public List<UnidadeResponse> listarUnidadesDoProprietario(UUID proprietarioId) {
        return titularidadeRepository.findByProprietarioIdAndDataFimIsNull(proprietarioId).stream()
                .map(Titularidade::getUnidade)
                .map(this::toUnidadeResponse)
                .toList();
    }

    public UnidadeResponse buscarUnidadePorId(UUID unidadeId) {
        Unidade unidade = unidadeRepository.findById(unidadeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unidade não encontrada"));
        return toUnidadeResponse(unidade);
    }

    private UnidadeResponse toUnidadeResponse(Unidade unidade) {
        Titularidade titular = titularidadeRepository.findFirstByUnidadeIdAndDataFimIsNull(unidade.getId())
                .orElse(null);
        return new UnidadeResponse(
                unidade.getId(),
                unidade.getBloco(),
                unidade.getNumero(),
                unidade.getLabel(),
                titular != null ? titular.getProprietario().getId() : null,
                titular != null ? titular.getProprietario().getNome() : "Sem titular",
                titular != null ? titular.getProprietario().getEmail() : null
        );
    }
}
