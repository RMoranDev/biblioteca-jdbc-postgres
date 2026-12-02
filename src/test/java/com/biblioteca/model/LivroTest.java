package com.biblioteca.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Year;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Livro")
class LivroTest {

    @Test
    @DisplayName("cria livro válido e normaliza campos e ISBN")
    void criaLivroValidoENormaliza() {
        Livro livro = new Livro(
                "  Clean Code  ",
                "  Robert C. Martin  ",
                "978-0-13-235088-4",
                2008,
                "  Engenharia de Software  ");

        assertEquals("Clean Code", livro.getTitulo());
        assertEquals("Robert C. Martin", livro.getAutor());
        assertEquals("9780132350884", livro.getIsbn());
        assertEquals(2008, livro.getAnoPublicacao());
        assertEquals("Engenharia de Software", livro.getCategoria());
    }

    @Test
    @DisplayName("normaliza ISBN-10 com dígito X minúsculo")
    void normalizaIsbn10ComX() {
        assertEquals("080442957X", Livro.normalizarIsbn("0-8044-2957-x"));
    }

    @Test
    @DisplayName("rejeita campos inválidos no construtor")
    void rejeitaCamposInvalidos() {
        int anoFuturo = Year.now().getValue() + 1;

        assertThrows(IllegalArgumentException.class,
                () -> new Livro("   ", "Autor", "9780132350884", 2008, "Tech"));
        assertThrows(IllegalArgumentException.class,
                () -> new Livro("Título", "", "9780132350884", 2008, "Tech"));
        assertThrows(IllegalArgumentException.class,
                () -> new Livro("Título", "Autor", "12345", 2008, "Tech"));
        assertThrows(IllegalArgumentException.class,
                () -> new Livro("Título", "Autor", "9780132350884", 1449, "Tech"));
        assertThrows(IllegalArgumentException.class,
                () -> new Livro("Título", "Autor", "9780132350884", anoFuturo, "Tech"));
        assertThrows(IllegalArgumentException.class,
                () -> new Livro("Título", "Autor", "9780132350884", 2008, null));
    }

    @Test
    @DisplayName("equals e hashCode usam ISBN normalizado")
    void equalsEHashCodePorIsbn() {
        Livro l1 = new Livro("Livro A", "Autor A", "978-0-13-235088-4", 2008, "Tech");
        Livro l2 = new Livro("Livro B", "Autor B", "9780132350884", 2010, "Outro");

        assertEquals(l1, l2);
        assertEquals(l1.hashCode(), l2.hashCode());
    }
}
