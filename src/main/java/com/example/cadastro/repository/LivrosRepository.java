package com.example.cadastro.repository;

import com.example.cadastro.entities.LivrosModel;
import com.example.cadastro.entities.SituacaoEmprestimo;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LivrosRepository
        extends JpaRepository<LivrosModel, Long> {

    @Query("""
    select livro
    from LivrosModel livro
    where livro.ativo = true
      and exists (
          select exemplar.id
          from Exemplar exemplar
          where exemplar.livro = livro
            and exemplar.ativo = true
            and not exists (
                select emprestimo.id
                from Emprestimo emprestimo
                where emprestimo.exemplar = exemplar
                  and emprestimo.situacao = :situacao
            )
      )
    """)
    List<LivrosModel> findDisponiveis(
            @Param("situacao")SituacaoEmprestimo situacao
            );

    List<LivrosModel> findByAtivoTrue();
    List<LivrosModel> findByAtivoFalse();
    Page<LivrosModel> findByAtivo(boolean ativo, Pageable pageable);

    @Query("""
            select livro
            from LivrosModel livro
            where livro.ativo = :ativo
              and lower(livro.nome) like lower(concat('%', :termo, '%'))
            """)
    Page<LivrosModel> buscarPorAtivoENome(
            @Param("ativo") boolean ativo,
            @Param("termo") String termo,
            Pageable pageable
    );

    long countByAtivoTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select livro from LivrosModel livro where livro.id = :id")
    Optional<LivrosModel> buscarPorIdComBloqueio(@Param("id") Long id);
}