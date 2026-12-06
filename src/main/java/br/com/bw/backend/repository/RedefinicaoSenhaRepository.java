package br.com.bw.backend.repository;

import br.com.bw.backend.entity.RedefinicaoSenha;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RedefinicaoSenhaRepository extends JpaRepository<RedefinicaoSenha, Integer> {

    Optional<RedefinicaoSenha> findByTokenHash(String tokenHash);

    boolean existsByUsuarioIdAndCriadoEmAfter(Integer usuarioId, LocalDateTime limite);

    @Modifying(flushAutomatically = true)
    @Query("""
            UPDATE RedefinicaoSenha r
               SET r.usadoEm = :agora
             WHERE r.usuario.id = :usuarioId
               AND r.usadoEm IS NULL
            """)
    int invalidarPendentes(@Param("usuarioId") Integer usuarioId,
                           @Param("agora") LocalDateTime agora);
}