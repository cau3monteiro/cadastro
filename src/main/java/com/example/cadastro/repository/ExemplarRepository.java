package com.example.cadastro.repository;

import com.example.cadastro.dto.ExemplarResumo;
import com.example.cadastro.entities.Exemplar;
import com.example.cadastro.entities.SituacaoEmprestimo;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ExemplarRepository extends JpaRepository<Exemplar, Long> {

    boolean existsByCodigoPatrimonio(String codigoPatrimonio);

    @Query("""
            select exemplar
            from Exemplar exemplar
            where exemplar.livro.id = :livroId
              and exemplar.livro.ativo = true
              and exemplar.ativo = true
            """)
    List<Exemplar> findAtivosPorLivro(@Param("livroId") Long livroId);

    @Query("""
            select exemplar
            from Exemplar exemplar
            where exemplar.livro.id = :livroId
              and exemplar.livro.ativo = true
              and exemplar.ativo = true
              and (
                  :termo is null
                  or lower(exemplar.codigoPatrimonio)
                      like lower(concat('%', :termo, '%'))
              )
            """)
    Page<Exemplar> buscarAtivosPorLivroPaginado(
            @Param("livroId") Long livroId,
            @Param("termo") String termo,
            Pageable pageable
    );

    @Modifying
    @Query("delete from Exemplar e where e.livro.id = :livroId")
    void excluirPorLivroId(@Param("livroId") Long livroId);

    @Query("""
            select exemplar
            from Exemplar exemplar
            where exemplar.livro.id = :livroId
              and exemplar.livro.ativo = true
              and exemplar.ativo = true
              and not exists (
                  select emprestimo.id
                  from Emprestimo emprestimo
                  where emprestimo.exemplar = exemplar
                    and emprestimo.situacao = :situacao
              )
            """)
    List<Exemplar> findDisponiveisPorLivro(
            @Param("livroId") Long livroId,
            @Param("situacao") SituacaoEmprestimo situacao
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                true
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.livro.id = :livroId
              and exemplar.livro.ativo = true
              and exemplar.ativo = true
              and not exists (
                  select emprestimo.id
                  from Emprestimo emprestimo
                  where emprestimo.exemplar = exemplar
                    and emprestimo.situacao = :situacao
              )
              and (
                  :termo is null
                  or lower(livro.nome) like lower(concat('%', :termo, '%'))
                  or lower(exemplar.codigoPatrimonio) like lower(concat('%', :termo, '%'))
              )
            """)
    Page<ExemplarResumo> buscarDisponiveisPorLivroPaginado(
            @Param("livroId") Long livroId,
            @Param("situacao") SituacaoEmprestimo situacao,
            @Param("termo") String termo,
            Pageable pageable
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                true
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.ativo = true
              and livro.ativo = true
              and not exists (
                  select emprestimo.id
                  from Emprestimo emprestimo
                  where emprestimo.exemplar = exemplar
                    and emprestimo.situacao = :situacao
              )
            order by livro.nome, exemplar.codigoPatrimonio
            """)
    List<ExemplarResumo> findTodosDisponiveis(
            @Param("situacao") SituacaoEmprestimo situacao
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                true
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.ativo = true
              and livro.ativo = true
              and not exists (
                  select emprestimo.id
                  from Emprestimo emprestimo
                  where emprestimo.exemplar = exemplar
                    and emprestimo.situacao = :situacao
              )
            order by livro.nome, exemplar.codigoPatrimonio
            """)
    Page<ExemplarResumo> findTodosDisponiveisPaginado(
            @Param("situacao") SituacaoEmprestimo situacao,
            Pageable pageable
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                true
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.ativo = true
              and livro.ativo = true
              and (
                  lower(livro.nome) like lower(concat('%', :termo, '%'))
                  or lower(exemplar.codigoPatrimonio) like lower(concat('%', :termo, '%'))
              )
              and not exists (
                  select emprestimo.id
                  from Emprestimo emprestimo
                  where emprestimo.exemplar = exemplar
                    and emprestimo.situacao = :situacao
              )
            order by livro.nome, exemplar.codigoPatrimonio
            """)
    Page<ExemplarResumo> buscarTodosDisponiveisPaginado(
            @Param("situacao") SituacaoEmprestimo situacao,
            @Param("termo") String termo,
            Pageable pageable
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                case when exists (
                    select emprestimo.id
                    from Emprestimo emprestimo
                    where emprestimo.exemplar = exemplar
                      and emprestimo.situacao = :situacao
                ) then false else true end
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.livro.id = :livroId
              and exemplar.ativo = true
              and livro.ativo = true
            order by exemplar.codigoPatrimonio
            """)
    List<ExemplarResumo> findResumoAtivosPorLivro(
            @Param("livroId") Long livroId,
            @Param("situacao") SituacaoEmprestimo situacao
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                case when exists (
                    select emprestimo.id
                    from Emprestimo emprestimo
                    where emprestimo.exemplar = exemplar
                      and emprestimo.situacao = :situacao
                ) then false else true end
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.livro.id = :livroId
              and exemplar.ativo = true
              and livro.ativo = true
            """)
    Page<ExemplarResumo> findResumoAtivosPorLivroPaginado(
            @Param("livroId") Long livroId,
            @Param("situacao") SituacaoEmprestimo situacao,
            Pageable pageable
    );

    @Query("""
            select new com.example.cadastro.dto.ExemplarResumo(
                exemplar.id,
                livro.id,
                livro.nome,
                exemplar.codigoPatrimonio,
                case when exists (
                    select emprestimo.id
                    from Emprestimo emprestimo
                    where emprestimo.exemplar = exemplar
                      and emprestimo.situacao = :situacao
                ) then false else true end
            )
            from Exemplar exemplar
            join exemplar.livro livro
            where exemplar.livro.id = :livroId
              and exemplar.ativo = true
              and livro.ativo = true
              and lower(exemplar.codigoPatrimonio)
                  like lower(concat('%', :termo, '%'))
            """)
    Page<ExemplarResumo> buscarResumoAtivosPorLivroPaginado(
            @Param("livroId") Long livroId,
            @Param("situacao") SituacaoEmprestimo situacao,
            @Param("termo") String termo,
            Pageable pageable
    );

    @Query("""
            select exemplar
            from Exemplar exemplar
            where exemplar.livro.id = :livroId
              and exemplar.ativo = false
            """)
    Page<Exemplar> findInativosPorLivroPaginado(
            @Param("livroId") Long livroId,
            Pageable pageable
    );

    @Query("""
            select exemplar
            from Exemplar exemplar
            where exemplar.livro.id = :livroId
              and exemplar.ativo = false
              and lower(exemplar.codigoPatrimonio)
                  like lower(concat('%', :termo, '%'))
            """)
    Page<Exemplar> buscarInativosPorLivroPaginado(
            @Param("livroId") Long livroId,
            @Param("termo") String termo,
            Pageable pageable
    );

    List<Exemplar> findByLivroIdAndAtivoFalse(Long livroId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Exemplar e where e.id = :id")
    Optional<Exemplar> buscarPorIdComBloqueio(@Param("id") Long id);
}
