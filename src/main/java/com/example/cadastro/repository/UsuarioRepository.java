package com.example.cadastro.repository;

import com.example.cadastro.entities.Usuario;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdNot(String cpf, Long id);

    List<Usuario> findByAtivoTrue();

    List<Usuario> findByAtivoFalse();

    Page<Usuario> findByAtivo(boolean ativo, Pageable pageable);

    @Query("""
            select usuario
            from Usuario usuario
            where usuario.ativo = :ativo
              and (
                  lower(usuario.nome) like lower(concat('%', :termo, '%'))
                  or lower(usuario.email) like lower(concat('%', :termo, '%'))
              )
            """)
    Page<Usuario> buscarPorAtivoENomeOuEmail(
            @Param("ativo") boolean ativo,
            @Param("termo") String termo,
            Pageable pageable
    );

    long countByAtivoTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select usuario from Usuario usuario where usuario.id = :id")
    Optional<Usuario> buscarPorIdComBloqueio(@Param("id") Long id);
}
