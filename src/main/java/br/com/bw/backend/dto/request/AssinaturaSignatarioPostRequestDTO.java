package br.com.bw.backend.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.hibernate.validator.constraints.br.CPF;

public record AssinaturaSignatarioPostRequestDTO(
        @NotBlank(message = "Nome do signatário é obrigatório")
        String nome,

        @NotBlank(message = "E-mail do signatário é obrigatório")
        @Email(message = "E-mail do signatário inválido")
        String email,

        @CPF(message = "CPF do signatário inválido")
        @Pattern(regexp = "(?:[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2})",
                message = "CPF deve conter 11 dígitos, com ou sem máscara")
        String cpf,

        @Pattern(regexp = "(?:[0-9]{10,11}|\\([0-9]{2}\\) ?[0-9]{4,5}-[0-9]{4})",
                message = "Telefone deve conter DDD e 8 ou 9 dígitos, sem DDI")
        String telefone
) {
    public AssinaturaSignatarioPostRequestDTO {
        cpf = cpf == null || cpf.isBlank() ? null : cpf.trim();
        telefone = telefone == null || telefone.isBlank() ? null : telefone.trim();
    }
}
