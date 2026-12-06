package br.com.bw.backend.controller;

import br.com.bw.backend.dto.request.EsqueciSenhaPostRequestDTO;
import br.com.bw.backend.dto.request.LoginPostRequestDTO;
import br.com.bw.backend.dto.request.RedefinirSenhaPostRequestDTO;
import br.com.bw.backend.dto.response.AuthGetResponseDTO;
import br.com.bw.backend.service.AuthService;
import br.com.bw.backend.service.SenhaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("v1/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Login, emissão de token JWT e recuperação de senha")
public class AuthController {

    private final AuthService authService;
    private final SenhaService senhaService;

    @PostMapping("/login")
    @Operation(
            summary = "Autenticar usuário",
            description = "Valida e-mail e senha e retorna um token JWT para uso nos demais endpoints da API. "
                    + "Após 3 senhas incorretas seguidas a conta fica bloqueada por 15 minutos.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de entrada inválidos"),
            @ApiResponse(responseCode = "401", description = "E-mail ou senha inválidos, ou usuário inativo"),
            @ApiResponse(responseCode = "423", description = "Conta bloqueada por excesso de tentativas")
    })
    public ResponseEntity<AuthGetResponseDTO> login(@Valid @RequestBody LoginPostRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.OK).body(authService.login(dto));
    }

    @PostMapping("/esqueci-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Solicitar redefinição de senha",
            description = "Envia ao e-mail informado um link para redefinir a senha, válido por 60 minutos e de uso único. "
                    + "Responde sempre 204, exista ou não uma conta com esse e-mail.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pedido recebido"),
            @ApiResponse(responseCode = "400", description = "E-mail inválido")
    })
    public void forgotPassword(@Valid @RequestBody EsqueciSenhaPostRequestDTO dto) {
        senhaService.requestReset(dto);
    }

    @PostMapping("/redefinir-senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Redefinir senha",
            description = "Define uma nova senha a partir do token recebido por e-mail. "
                    + "Também desbloqueia a conta e invalida os outros links pendentes.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Senha redefinida com sucesso"),
            @ApiResponse(responseCode = "400", description = "Senhas não conferem, ou link inválido, usado ou expirado")
    })
    public void resetPassword(@Valid @RequestBody RedefinirSenhaPostRequestDTO dto) {
        senhaService.resetPassword(dto);
    }
}