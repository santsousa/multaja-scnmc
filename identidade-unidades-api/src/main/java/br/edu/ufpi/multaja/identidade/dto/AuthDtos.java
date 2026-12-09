package br.edu.ufpi.multaja.identidade.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

public class AuthDtos {

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String senha
    ) {}

    public record UsuarioResponse(
            UUID id,
            String nome,
            String email,
            String perfil,
            String nivelPermissao,
            List<UnidadeResponse> unidades
    ) {}

    public record LoginResponse(
            String token,
            UsuarioResponse usuario
    ) {}

    public record UnidadeResponse(
            UUID id,
            String bloco,
            String numero,
            String label,
            UUID proprietarioId,
            String proprietarioNome,
            String proprietarioEmail
    ) {}
}
