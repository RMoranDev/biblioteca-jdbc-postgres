package com.biblioteca.service;

import static org.junit.jupiter.api.Assertions.*;

import com.biblioteca.exception.ExemplarNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusExemplar;
import com.biblioteca.model.Usuario;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ExemplarService")
class ExemplarServiceTest {

    private InMemoryDAOs.FakeLivroDAO livroDAO;
    private InMemoryDAOs.FakeExemplarDAO exemplarDAO;
    private InMemoryDAOs.FakeEmprestimoDAO emprestimoDAO;
    private LivroService livroService;
    private ExemplarService exemplarService;
    private Livro livro;

    @BeforeEach
    void setUp() {
        livroDAO = new InMemoryDAOs.FakeLivroDAO();
        exemplarDAO = new InMemoryDAOs.FakeExemplarDAO();
        emprestimoDAO = new InMemoryDAOs.FakeEmprestimoDAO();
        livroService = new LivroService(livroDAO, exemplarDAO);
        exemplarService = new ExemplarService(exemplarDAO, livroService, emprestimoDAO);
        livro = livroService.cadastrar(
                new Livro("Clean Code", "Robert C. Martin", "9780132350884", 2008, "Tech"));
    }

    @Test
    @DisplayName("cadastra exemplar e impede código de patrimônio duplicado ignorando caixa")
    void impedeCodigoDuplicado() {
        Exemplar salvo = exemplarService.cadastrar(new Exemplar(livro, "pat-001", "Novo"));

        assertNotNull(salvo.getId());
        assertEquals("PAT-001", salvo.getCodigoPatrimonio());
        assertThrows(RegraNegocioException.class,
                () -> exemplarService.cadastrar(new Exemplar(livro, "  PAT-001 ", null)));
    }

    @Test
    @DisplayName("marca exemplar disponível como perdido e impede repetir")
    void marcaComoPerdido() {
        Exemplar salvo = exemplarService.cadastrar(new Exemplar(livro, "PAT-002", null));

        exemplarService.marcarComoPerdido(salvo.getId());

        assertEquals(StatusExemplar.PERDIDO, exemplarService.buscarPorId(salvo.getId()).getStatus());
        assertThrows(RegraNegocioException.class, () -> exemplarService.marcarComoPerdido(salvo.getId()));
    }

    @Test
    @DisplayName("impede exclusão de exemplar com histórico de empréstimos")
    void impedeExclusaoComHistorico() {
        Exemplar exemplar = exemplarService.cadastrar(new Exemplar(livro, "PAT-003", null));
        Usuario usuario = new Usuario("Ana", "52998224725", "ana@email.com", null);
        usuario.setId(1L);
        Emprestimo emp = emprestimoDAO.registrarComExemplarDisponivel(
                new Emprestimo(exemplar, usuario, LocalDate.now().plusDays(7)));
        emp.cancelar();
        emprestimoDAO.finalizarComExemplarDisponivel(emp);

        assertThrows(RegraNegocioException.class, () -> exemplarService.deletar(exemplar.getId()));
    }

    @Test
    @DisplayName("lança ExemplarNaoEncontradoException para ID inexistente")
    void lancaExcecaoQuandoNaoEncontrado() {
        assertThrows(ExemplarNaoEncontradoException.class, () -> exemplarService.buscarPorId(999L));
    }
}
