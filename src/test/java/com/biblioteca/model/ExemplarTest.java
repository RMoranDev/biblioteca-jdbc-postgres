package com.biblioteca.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Exemplar")
class ExemplarTest {

    private Livro novoLivro() {
        Livro livro = new Livro("Clean Code", "Robert C. Martin", "9780132350884", 2008, "Tech");
        livro.setId(1L);
        return livro;
    }

    @Test
    @DisplayName("cria exemplar disponível normalizando patrimônio em maiúsculas")
    void criaExemplarValido() {
        Exemplar exemplar = new Exemplar(novoLivro(), "  pat-001  ", "  Capa dura  ");

        assertEquals("PAT-001", exemplar.getCodigoPatrimonio());
        assertEquals(StatusExemplar.DISPONIVEL, exemplar.getStatus());
        assertEquals("Capa dura", exemplar.getObservacoes());
        assertEquals(1L, exemplar.getLivroId());
    }

    @Test
    @DisplayName("rejeita livro nulo e código de patrimônio vazio")
    void rejeitaDadosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Exemplar(null, "PAT-001", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Exemplar(novoLivro(), "   ", null));
    }

    @Test
    @DisplayName("equals e hashCode usam código de patrimônio normalizado")
    void equalsEHashCode() {
        Exemplar e1 = new Exemplar(novoLivro(), "pat-001", null);
        Exemplar e2 = new Exemplar(novoLivro(), "PAT-001", "Obs");

        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
    }
}
