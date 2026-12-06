package br.com.bw.backend.service;

import br.com.bw.backend.dto.request.LoginPostRequestDTO;
import br.com.bw.backend.dto.response.AuthGetResponseDTO;
import br.com.bw.backend.entity.Usuario;
import br.com.bw.backend.exception.UnauthorizedException;
import br.com.bw.backend.repository.UsuarioRepository;
import br.com.bw.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private static final String MENSAGEM_ERRO = "E-mail ou senha inválidos";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${app.login.max-tentativas:3}")
    private int maxTentativas;

    @Value("${app.login.bloqueio-minutos:15}")
    private long bloqueioMinutos;

    public AuthGetResponseDTO login(LoginPostRequestDTO dto) {
        String email = dto.email().trim().toLowerCase();
        log.info("Tentativa de login - email: {}", email);

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElse(null);

        if (usuario != null && isLocked(usuario)) {
            log.warn("Login negado - conta bloqueada - id: {}", usuario.getId());
            throw lockedAccount(usuario);
        }

        String hash = usuario != null ? usuario.getSenhaHash() : HASH_FALSO;
        boolean senhaOk = passwordEncoder.matches(dto.senha(), hash);

        if (usuario != null && !senhaOk) {
            registerFailure(usuario);
        }

        if (usuario == null || !senhaOk || !Boolean.TRUE.equals(usuario.getAtivo())) {
            log.warn("Login negado - email: {}", email);
            throw new UnauthorizedException(MENSAGEM_ERRO);
        }

        resetFailures(usuario);

        String token = jwtService.gerar(usuario.getId(), usuario.getEmail(), usuario.getPerfil());
        log.info("Login realizado com sucesso - id: {}", usuario.getId());

        return new AuthGetResponseDTO(
                token,
                "Bearer",
                jwtService.getExpiracaoSegundos(),
                usuario.getId(),
                usuario.getNome());
    }

    private void registerFailure(Usuario usuario) {
        int tentativas = (usuario.getTentativasLoginFalhas() == null ? 0 : usuario.getTentativasLoginFalhas()) + 1;

        if (tentativas >= maxTentativas) {
            usuario.setTentativasLoginFalhas(0);
            usuario.setBloqueadoAte(LocalDateTime.now().plusMinutes(bloqueioMinutos));
            usuarioRepository.save(usuario);
            log.warn("Conta bloqueada por excesso de tentativas - id: {}", usuario.getId());
            throw lockedAccount(usuario);
        }

        usuario.setTentativasLoginFalhas(tentativas);
        usuarioRepository.save(usuario);
        log.warn("Senha incorreta - id: {}, tentativas: {}", usuario.getId(), tentativas);
    }

    private void resetFailures(Usuario usuario) {
        boolean temContador = usuario.getTentativasLoginFalhas() != null && usuario.getTentativasLoginFalhas() > 0;
        if (temContador || usuario.getBloqueadoAte() != null) {
            usuario.setTentativasLoginFalhas(0);
            usuario.setBloqueadoAte(null);
            usuarioRepository.save(usuario);
        }
    }

    private boolean isLocked(Usuario usuario) {
        return usuario.getBloqueadoAte() != null && usuario.getBloqueadoAte().isAfter(LocalDateTime.now());
    }

    private ResponseStatusException lockedAccount(Usuario usuario) {
        long minutos = Math.max(1, (long) Math.ceil(
                Duration.between(LocalDateTime.now(), usuario.getBloqueadoAte()).toSeconds() / 60.0));
        return new ResponseStatusException(HttpStatus.LOCKED,
                "Conta bloqueada por excesso de tentativas. Tente novamente em " + minutos
                        + " minuto(s) ou use \"Esqueci minha senha\".");
    }

    private static final String HASH_FALSO =
            "$2a$10$7EqJtq98hPqEX7fNZaFWoOa1v3N6Q9u2Zb1x0J8mY4kLw5eDq3sVa";
}