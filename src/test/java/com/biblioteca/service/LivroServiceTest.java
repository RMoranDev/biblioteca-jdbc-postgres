package com.biblioteca.service;

import static org.junit.jupiter.api.Assertions.*;

import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("LivroService")
class LivroServiceTest {

    private InMemoryDAOs.FakeLivroDAO livroDAO;
    private InMemoryDAOs.FakeExemplarDAO exemplarDAO;
    private LivroService livroService;

    @BeforeEach
    void setUp() {
        livroDAO = new InMemoryDAOs.FakeLivroDAO();
        exemplarDAO = new InMemoryDAOs.FakeExemplarDAO();
        livroService = new LivroService(livroDAO, exemplarDAO);
    }

    @Test
    @DisplayName("cadastra livro e encontra por ISBN mesmo com hífens")
    void cadastraEBuscaPorIsbnNormalizado() {
        Livro salvo = livroService.cadastrar(
                new Livro("Clean Code", "Robert C. Martin", "978-0-13-235088-4", 2008, "Tech"));

        assertNotNull(salvo.getId());
        assertTrue(livroService.buscarPorIsbn("978-0-13-235088-4").isPresent());
        assertTrue(livroService.buscarPorIsbn("9780132350884").isPresent());
    }

    @Test
    @DisplayName("impede cadastro e atualização com ISBN duplicado")
    void impedeIsbnDuplicado() {
        Livro l1 = livroService.cadastrar(
                new Livro("Livro 1", "Autor 1", "9780132350884", 2008, "Tech"));
        Livro l2 = livroService.cadastrar(
                new Livro("Livro 2", "Autor 2", "9780134685991", 2018, "Tech"));

        assertThrows(RegraNegocioException.class,
                () -> livroService.cadastrar(new Livro("Outro", "Autor", "978-0-13-235088-4", 2020, "Tech")));

        l2.setIsbn(l1.getIsbn());
        assertThrows(RegraNegocioException.class, () -> livroService.atualizar(l2));
    }

    @Test
    @DisplayName("impede exclusão de livro que possui exemplares cadastrados")
    void impedeExclusaoComExemplares() {
        Livro livro = livroService.cadastrar(
                new Livro("Clean Code", "Robert C. Martin", "9780132350884", 2008, "Tech"));
        exemplarDAO.salvar(new Exemplar(livro, "PAT-001", null));

        assertThrows(RegraNegocioException.class, () -> livroService.deletar(livro.getId()));
    }

    @Test
    @DisplayName("lança LivroNaoEncontradoException para ID inexistente")
    void lancaExcecaoQuandoNaoEncontrado() {
        assertThrows(LivroNaoEncontradoException.class, () -> livroService.buscarPorId(999L));
    }
}
