package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.EsqueciSenhaPostRequestDTO;
import br.com.bw.backend.dto.request.RedefinirSenhaPostRequestDTO;
import br.com.bw.backend.entity.RedefinicaoSenha;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.exception.BusinessValidationException;
import br.com.bw.backend.repository.RedefinicaoSenhaRepository;
import br.com.bw.backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class SenhaService {

    private static final long INTERVALO_ENTRE_PEDIDOS_MINUTOS = 1;

    private final UsuarioRepository usuarioRepository;
    private final RedefinicaoSenhaRepository redefinicaoRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Value("${app.cadastro.base-url}")
    private String baseUrl;

    @Value("${app.senha.token-validade-minutos:60}")
    private long validadeMinutos;

    /**
     * Termina sempre sem erro, exista ou não a conta, para não revelar quais e-mails estão cadastrados.
     */
    @Transactional
    public void requestReset(EsqueciSenhaPostRequestDTO dto) {
        String email = dto.email().trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())) {
            log.info("Pedido de redefinição ignorado - e-mail sem conta ativa");
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        if (redefinicaoRepository.existsByUsuarioIdAndCriadoEmAfter(
                usuario.getId(), agora.minusMinutes(INTERVALO_ENTRE_PEDIDOS_MINUTOS))) {
            log.info("Pedido de redefinição ignorado - novo pedido em menos de {} min - id: {}",
                    INTERVALO_ENTRE_PEDIDOS_MINUTOS, usuario.getId());
            return;
        }

        redefinicaoRepository.invalidarPendentes(usuario.getId(), agora);

        String token = tokenService.generate();
        redefinicaoRepository.save(RedefinicaoSenha.builder()
                .usuario(usuario)
                .tokenHash(tokenService.hash(token))
                .expiraEm(agora.plusMinutes(validadeMinutos))
                .build());

        try {
            emailService.sendPasswordReset(
                    usuario.getEmail(),
                    usuario.getNome(),
                    baseUrl + "/redefinir-senha?token=" + token,
                    validadeMinutos);
            log.info("E-mail de redefinição de senha enviado - id: {}", usuario.getId());
        } catch (ResponseStatusException e) {
            log.error("Não foi possível enviar o e-mail de redefinição - id: {}", usuario.getId());
        }
    }

    @Transactional
    public void resetPassword(RedefinirSenhaPostRequestDTO dto) {
        if (!dto.senha().equals(dto.confirmarSenha())) {
            throw new BusinessValidationException("As senhas não conferem");
        }

        LocalDateTime agora = LocalDateTime.now();

        RedefinicaoSenha redefinicao = redefinicaoRepository.findByTokenHash(tokenService.hash(dto.token()))
                .filter(r -> r.getUsadoEm() == null)
                .filter(r -> r.getExpiraEm().isAfter(agora))
                .orElseThrow(this::invalidLink);

        Usuario usuario = redefinicao.getUsuario();
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw invalidLink();
        }

        usuario.setSenhaHash(passwordEncoder.encode(dto.senha()));
        usuario.setTentativasLoginFalhas(0);
        usuario.setBloqueadoAte(null);
        usuarioRepository.save(usuario);

        redefinicao.setUsadoEm(agora);
        redefinicaoRepository.invalidarPendentes(usuario.getId(), agora);

        log.info("Senha redefinida com sucesso - id: {}", usuario.getId());
    }

    private ResponseStatusException invalidLink() {
        log.warn("Link de redefinição de senha inválido, usado ou expirado");
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Link inválido ou expirado");
    }
}