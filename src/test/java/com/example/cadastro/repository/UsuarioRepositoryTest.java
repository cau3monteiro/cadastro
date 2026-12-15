package com.example.cadastro.repository;

import com.example.cadastro.CadastroApplication;
import com.example.cadastro.entities.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(classes = CadastroApplication.class)
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    @Transactional
    void deveImpedirCpfDuplicadoNoBanco() {
        String cpf = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );

        usuarioRepository.saveAndFlush(criarUsuario("primeiro", cpf));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> usuarioRepository.saveAndFlush(criarUsuario("segundo", cpf))
        );
    }

    @Test
    @Transactional
    void deveFiltrarEOrdenarUsuariosPorEstadoEmPaginas() {
        String sufixo = Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
        Usuario primeiroAtivo = usuarioRepository.save(criarUsuario("primeiro-" + sufixo, cpfUnico()));
        Usuario segundoAtivo = usuarioRepository.save(criarUsuario("segundo-" + sufixo, cpfUnico()));
        Usuario inativo = criarUsuario("inativo-" + sufixo, cpfUnico());
        inativo.setAtivo(false);
        inativo = usuarioRepository.save(inativo);
        Usuario terceiroAtivo = usuarioRepository.save(criarUsuario("terceiro-" + sufixo, cpfUnico()));

        Page<Usuario> primeiraPagina = usuarioRepository.findByAtivo(
                true,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "id"))
        );
        Page<Usuario> segundaPagina = usuarioRepository.findByAtivo(
                true,
                PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "id"))
        );
        Page<Usuario> paginaInativos = usuarioRepository.findByAtivo(
                false,
                PageRequest.of(0, 2, Sort.by(Sort.Direction.ASC, "id"))
        );

        assertEquals(List.of(primeiroAtivo.getId(), segundoAtivo.getId()),
                primeiraPagina.getContent().stream().map(Usuario::getId).toList());
        assertEquals(true, primeiraPagina.isFirst());
        assertEquals(false, primeiraPagina.isLast());
        assertEquals(3, primeiraPagina.getTotalElements());
        assertEquals(2, primeiraPagina.getTotalPages());
        assertEquals(List.of(terceiroAtivo.getId()),
                segundaPagina.getContent().stream().map(Usuario::getId).toList());
        assertEquals(false, segundaPagina.isFirst());
        assertEquals(true, segundaPagina.isLast());
        assertEquals(3, segundaPagina.getTotalElements());
        assertEquals(List.of(inativo.getId()),
                paginaInativos.getContent().stream().map(Usuario::getId).toList());
        assertEquals(true, paginaInativos.isFirst());
        assertEquals(true, paginaInativos.isLast());
        assertEquals(1, paginaInativos.getTotalElements());
    }

    @Test
    @Transactional
    void deveBuscarAtivosPorNomeOuEmail() {
        Usuario usuario = criarUsuario("Ana Silva", cpfUnico());
        usuario.setEmail("ana.silva@example.com");
        usuario = usuarioRepository.save(usuario);

        Usuario outroUsuario = criarUsuario("João Souza", cpfUnico());
        outroUsuario.setEmail("joao.souza@example.com");
        usuarioRepository.save(outroUsuario);

        Page<Usuario> paginaNome = usuarioRepository.buscarPorAtivoENomeOuEmail(
                true,
                "ana",
                PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"))
        );
        Page<Usuario> paginaEmail = usuarioRepository.buscarPorAtivoENomeOuEmail(
                true,
                "ana.silva",
                PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "id"))
        );

        assertEquals(List.of(usuario.getId()),
                paginaNome.getContent().stream().map(Usuario::getId).toList());
        assertEquals(List.of(usuario.getId()),
                paginaEmail.getContent().stream().map(Usuario::getId).toList());
    }

    private Usuario criarUsuario(String identificador, String cpf) {
        Usuario usuario = new Usuario();
        usuario.setNome("Usuário " + identificador);
        usuario.setEmail(identificador + "@example.com");
        usuario.setCpf(cpf);
        return usuario;
    }

    private String cpfUnico() {
        return Long.toString(
                ThreadLocalRandom.current().nextLong(10_000_000_000L, 100_000_000_000L)
        );
    }
}
