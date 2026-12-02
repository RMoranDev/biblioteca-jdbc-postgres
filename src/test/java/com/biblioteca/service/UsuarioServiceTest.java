package com.biblioteca.service;

import static org.junit.jupiter.api.Assertions.*;

import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.exception.UsuarioNaoEncontradoException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.model.Usuario;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("UsuarioService")
class UsuarioServiceTest {

    private InMemoryDAOs.FakeUsuarioDAO usuarioDAO;
    private InMemoryDAOs.FakeEmprestimoDAO emprestimoDAO;
    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioDAO = new InMemoryDAOs.FakeUsuarioDAO();
        emprestimoDAO = new InMemoryDAOs.FakeEmprestimoDAO();
        usuarioService = new UsuarioService(usuarioDAO, emprestimoDAO);
    }

    @Test
    @DisplayName("cadastra usuário e busca por CPF com ou sem máscara")
    void cadastraEBuscaPorCpf() {
        Usuario salvo = usuarioService.cadastrar(
                new Usuario("Ana", "529.982.247-25", "Ana@Email.com", null));

        assertNotNull(salvo.getId());
        assertEquals("ana@email.com", salvo.getEmail());
        assertTrue(usuarioService.buscarPorCpf("529.982.247-25").isPresent());
        assertTrue(usuarioService.buscarPorCpf("52998224725").isPresent());
    }

    @Test
    @DisplayName("impede CPF ou e-mail duplicado (case-insensitive)")
    void impedeCpfEEmailDuplicados() {
        usuarioService.cadastrar(new Usuario("Ana", "52998224725", "ana@email.com", null));

        assertThrows(RegraNegocioException.class,
                () -> usuarioService.cadastrar(new Usuario("Outra", "529.982.247-25", "outra@email.com", null)));
        assertThrows(RegraNegocioException.class,
                () -> usuarioService.cadastrar(new Usuario("Outra", "11144477735", "ANA@EMAIL.COM", null)));
    }

    @Test
    @DisplayName("impede exclusão de usuário que possui histórico de empréstimos")
    void impedeExclusaoComHistoricoDeEmprestimos() {
        Usuario usuario = usuarioService.cadastrar(new Usuario("Ana", "52998224725", "ana@email.com", null));
        Livro livro = new Livro("Clean Code", "Robert C. Martin", "9780132350884", 2008, "Tech");
        livro.setId(1L);
        Exemplar exemplar = new Exemplar(livro, "PAT-001", null);
        exemplar.setId(1L);
        emprestimoDAO.registrarComExemplarDisponivel(
                new Emprestimo(exemplar, usuario, LocalDate.now().plusDays(7)));

        assertThrows(RegraNegocioException.class, () -> usuarioService.deletar(usuario.getId()));
    }

    @Test
    @DisplayName("lança UsuarioNaoEncontradoException para ID inexistente")
    void lancaExcecaoQuandoNaoEncontrado() {
        assertThrows(UsuarioNaoEncontradoException.class, () -> usuarioService.buscarPorId(999L));
    }
}
