package com.biblioteca.model;

import static org.junit.jupiter.api.Assertions.*;

import com.biblioteca.exception.RegraNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Emprestimo")
class EmprestimoTest {

    private Emprestimo novoEmprestimo(LocalDate dataPrevista) {
        Livro livro = new Livro("Clean Code", "Robert C. Martin", "9780132350884", 2008, "Tech");
        livro.setId(1L);
        Exemplar exemplar = new Exemplar(livro, "PAT-001", null);
        exemplar.setId(10L);
        Usuario usuario = new Usuario("Ana", "52998224725", "ana@email.com", null);
        usuario.setId(20L);
        return new Emprestimo(exemplar, usuario, dataPrevista);
    }

    @Test
    @DisplayName("inicia ativo com multa zerada e detecta atraso pela data")
    void iniciaAtivoEDetectaAtraso() {
        LocalDate previsao = LocalDate.of(2026, 6, 10);
        Emprestimo emprestimo = novoEmprestimo(previsao);

        assertEquals(StatusEmprestimo.ATIVO, emprestimo.getStatus());
        assertEquals(BigDecimal.ZERO, emprestimo.getMultaPaga());
        assertFalse(emprestimo.isAtrasado(LocalDate.of(2026, 6, 10)));
        assertTrue(emprestimo.isAtrasado(LocalDate.of(2026, 6, 11)));
    }

    @Test
    @DisplayName("registra devolução e impede nova devolução ou cancelamento")
    void registraDevolucao() {
        Emprestimo emprestimo = novoEmprestimo(LocalDate.now().plusDays(7));
        OffsetDateTime agora = OffsetDateTime.now().plusMinutes(1);

        emprestimo.registrarDevolucao(agora);

        assertEquals(StatusEmprestimo.DEVOLVIDO, emprestimo.getStatus());
        assertEquals(agora, emprestimo.getDataDevolucaoEfetiva());
        assertFalse(emprestimo.isAtrasado(LocalDate.now().plusDays(30)));
        assertThrows(RegraNegocioException.class, () -> emprestimo.registrarDevolucao(agora.plusMinutes(1)));
        assertThrows(RegraNegocioException.class, emprestimo::cancelar);
    }

    @Test
    @DisplayName("rejeita data de devolução anterior à data do empréstimo")
    void rejeitaDevolucaoAnteriorAoEmprestimo() {
        Emprestimo emprestimo = novoEmprestimo(LocalDate.now().plusDays(7));
        OffsetDateTime antes = emprestimo.getDataEmprestimo().minusHours(1);

        assertThrows(IllegalArgumentException.class, () -> emprestimo.registrarDevolucao(antes));
    }

    @Test
    @DisplayName("soma multa válida e rejeita valor negativo ou com mais de 2 casas")
    void validaMulta() {
        Emprestimo emprestimo = novoEmprestimo(LocalDate.now().plusDays(7));

        emprestimo.pagarMulta(new BigDecimal("5.50"));
        emprestimo.pagarMulta(new BigDecimal("2.25"));

        assertEquals(new BigDecimal("7.75"), emprestimo.getMultaPaga());
        assertThrows(IllegalArgumentException.class, () -> emprestimo.pagarMulta(new BigDecimal("-1.00")));
        assertThrows(IllegalArgumentException.class, () -> emprestimo.pagarMulta(new BigDecimal("1.234")));
    }
}
