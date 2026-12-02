package com.biblioteca.service;

import static org.junit.jupiter.api.Assertions.*;

import com.biblioteca.exception.EmprestimoNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusExemplar;
import com.biblioteca.model.Usuario;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("EmprestimoService")
class EmprestimoServiceTest {

    private InMemoryDAOs.FakeLivroDAO livroDAO;
    private InMemoryDAOs.FakeUsuarioDAO usuarioDAO;
    private InMemoryDAOs.FakeExemplarDAO exemplarDAO;
    private InMemoryDAOs.FakeEmprestimoDAO emprestimoDAO;
    private LivroService livroService;
    private UsuarioService usuarioService;
    private ExemplarService exemplarService;
    private EmprestimoService emprestimoService;

    private Usuario usuario;
    private Exemplar exemplar;

    @BeforeEach
    void setUp() {
        livroDAO = new InMemoryDAOs.FakeLivroDAO();
        usuarioDAO = new InMemoryDAOs.FakeUsuarioDAO();
        exemplarDAO = new InMemoryDAOs.FakeExemplarDAO();
        emprestimoDAO = new InMemoryDAOs.FakeEmprestimoDAO();

        livroService = new LivroService(livroDAO, exemplarDAO);
        usuarioService = new UsuarioService(usuarioDAO, emprestimoDAO);
        exemplarService = new ExemplarService(exemplarDAO, livroService, emprestimoDAO);
        emprestimoService = new EmprestimoService(emprestimoDAO, exemplarService, usuarioService);

        Livro livro = livroService.cadastrar(
                new Livro("Clean Code", "Robert C. Martin", "9780132350884", 2008, "Tech"));
        usuario = usuarioService.cadastrar(
                new Usuario("Ana", "52998224725", "ana@email.com", null));
        exemplar = exemplarService.cadastrar(new Exemplar(livro, "PAT-001", null));
    }

    @Test
    @DisplayName("registra empréstimo e marca exemplar como emprestado")
    void registraEmprestimo() {
        Emprestimo emprestimo = emprestimoService.cadastrar(usuario.getId(), exemplar.getId());

        assertNotNull(emprestimo.getId());
        assertEquals(StatusEmprestimo.ATIVO, emprestimo.getStatus());
        assertEquals(StatusExemplar.EMPRESTADO, exemplar.getStatus());
        assertEquals(LocalDate.now().plusDays(7), emprestimo.getDataPrevistaDevolucao());
    }

    @Test
    @DisplayName("impede empréstimo para usuário inativo ou com empréstimo em aberto")
    void validaRegrasDoUsuario() {
        usuario.setAtivo(false);
        assertThrows(RegraNegocioException.class,
                () -> emprestimoService.cadastrar(usuario.getId(), exemplar.getId()));

        usuario.setAtivo(true);
        emprestimoService.cadastrar(usuario.getId(), exemplar.getId());

        Livro outroLivro = livroService.buscarPorId(exemplar.getLivroId());
        Exemplar outroExemplar = exemplarService.cadastrar(new Exemplar(outroLivro, "PAT-002", null));
        assertThrows(RegraNegocioException.class,
                () -> emprestimoService.cadastrar(usuario.getId(), outroExemplar.getId()));
    }

    @Test
    @DisplayName("devolve empréstimo e libera exemplar")
    void devolveEmprestimo() {
        Emprestimo emprestimo = emprestimoService.cadastrar(usuario.getId(), exemplar.getId());

        Emprestimo devolvido = emprestimoService.devolver(emprestimo.getId());

        assertEquals(StatusEmprestimo.DEVOLVIDO, devolvido.getStatus());
        assertNotNull(devolvido.getDataDevolucaoEfetiva());
        assertEquals(StatusExemplar.DISPONIVEL, devolvido.getExemplar().getStatus());
    }

    @Test
    @DisplayName("renova empréstimo dentro do prazo e bloqueia se estiver atrasado")
    void renovaEmprestimo() {
        Emprestimo emprestimo = emprestimoService.cadastrar(usuario.getId(), exemplar.getId());
        LocalDate previsaoInicial = emprestimo.getDataPrevistaDevolucao();

        Emprestimo renovado = emprestimoService.renovar(emprestimo.getId());
        assertEquals(previsaoInicial.plusDays(7), renovado.getDataPrevistaDevolucao());

        renovado.setDataPrevistaDevolucao(LocalDate.now().minusDays(1));
        assertThrows(RegraNegocioException.class, () -> emprestimoService.renovar(renovado.getId()));
    }

    @Test
    @DisplayName("cancela empréstimo ativo e libera exemplar")
    void cancelaEmprestimo() {
        Emprestimo emprestimo = emprestimoService.cadastrar(usuario.getId(), exemplar.getId());

        Emprestimo cancelado = emprestimoService.cancelar(emprestimo.getId());

        assertEquals(StatusEmprestimo.CANCELADO, cancelado.getStatus());
        assertEquals(StatusExemplar.DISPONIVEL, cancelado.getExemplar().getStatus());
    }

    @Test
    @DisplayName("lança EmprestimoNaoEncontradoException para ID inexistente")
    void lancaExcecaoQuandoNaoEncontrado() {
        assertThrows(EmprestimoNaoEncontradoException.class, () -> emprestimoService.buscarPorId(999L));
    }
}
