package br.com.bw.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RedefinirSenhaPostRequestDTO(
        @NotBlank
        String token,
        @NotBlank @Size(min = 8, max = 72)
        String senha,
        @NotBlank @Size(min = 8, max = 72)
        String confirmarSenha
) {
}