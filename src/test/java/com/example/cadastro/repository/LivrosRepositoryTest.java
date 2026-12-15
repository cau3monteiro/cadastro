package com.example.cadastro.repository;

import com.example.cadastro.CadastroApplication;
import com.example.cadastro.entities.LivrosModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(classes = CadastroApplication.class)
class LivrosRepositoryTest {

    @Autowired
    private LivrosRepository livrosRepository;

    @Test
    @Transactional
    void deveFiltrarEOrdenarLivrosPorEstadoEmPaginas() {
        LivrosModel primeiroAtivo = livrosRepository.save(criarLivro("primeiro", true));
        LivrosModel inativo = livrosRepository.save(criarLivro("inativo", false));
        LivrosModel segundoAtivo = livrosRepository.save(criarLivro("segundo", true));
        LivrosModel terceiroAtivo = livrosRepository.save(criarLivro("terceiro", true));

        Page<LivrosModel> primeiraPagina = livrosRepository.findByAtivo(
                true,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "id"))
        );
        Page<LivrosModel> segundaPagina = livrosRepository.findByAtivo(
                true,
                PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "id"))
        );
        Page<LivrosModel> paginaInativos = livrosRepository.findByAtivo(
                false,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "id"))
        );

        assertEquals(List.of(primeiroAtivo.getId(), segundoAtivo.getId()),
                primeiraPagina.getContent().stream().map(LivrosModel::getId).toList());
        assertEquals(3, primeiraPagina.getTotalElements());
        assertEquals(2, primeiraPagina.getTotalPages());
        assertEquals(List.of(terceiroAtivo.getId()),
                segundaPagina.getContent().stream().map(LivrosModel::getId).toList());
        assertEquals(List.of(inativo.getId()),
                paginaInativos.getContent().stream().map(LivrosModel::getId).toList());
        assertTrue(primeiraPagina.isFirst());
        assertTrue(segundaPagina.isLast());
    }

    @Test
    @Transactional
    void deveBuscarLivrosAtivosPorNome() {
        LivrosModel ativo = livrosRepository.save(
                criarLivro("O Hobbit", true)
        );
        LivrosModel inativo = livrosRepository.save(
                criarLivro("Hobbit inativo", false)
        );

        Page<LivrosModel> paginaAtivos =
                livrosRepository.buscarPorAtivoENome(
                        true,
                        "hobbit",
                        PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"))
                );
        Page<LivrosModel> paginaInativos =
                livrosRepository.buscarPorAtivoENome(
                        false,
                        "hobbit",
                        PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"))
                );

        assertEquals(List.of(ativo.getId()),
                paginaAtivos.getContent().stream().map(LivrosModel::getId).toList());
        assertEquals(List.of(inativo.getId()),
                paginaInativos.getContent().stream().map(LivrosModel::getId).toList());
    }

    private LivrosModel criarLivro(String identificador, boolean ativo) {
        LivrosModel livro = new LivrosModel();
        livro.setNome("Livro de teste " + identificador);
        livro.setAtivo(ativo);
        return livro;
    }
}
