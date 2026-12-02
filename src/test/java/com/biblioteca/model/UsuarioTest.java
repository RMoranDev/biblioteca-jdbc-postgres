package com.biblioteca.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Usuario")
class UsuarioTest {

    @Test
    @DisplayName("cria usuário válido normalizando CPF, e-mail e telefone")
    void criaUsuarioValidoENormaliza() {
        Usuario usuario = new Usuario(
                "  Ana Silva  ",
                "529.982.247-25",
                "  Ana.Silva@Email.COM  ",
                "   ");

        assertEquals("Ana Silva", usuario.getNome());
        assertEquals("52998224725", usuario.getCpf());
        assertEquals("ana.silva@email.com", usuario.getEmail());
        assertNull(usuario.getTelefone());
        assertTrue(usuario.isAtivo());
    }

    @Test
    @DisplayName("rejeita nome, CPF e e-mail inválidos")
    void rejeitaDadosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("", "52998224725", "ana@email.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("Ana", "111.111.111-11", "ana@email.com", null));
        assertThrows(IllegalArgumentException.class,
                () -> new Usuario("Ana", "52998224725", "email-invalido", null));
    }

    @Test
    @DisplayName("mascara CPF no toString e compara equals por CPF")
    void mascaraCpfETestaEquals() {
        Usuario u1 = new Usuario("Ana", "529.982.247-25", "ana@email.com", null);
        Usuario u2 = new Usuario("Outra", "52998224725", "outra@email.com", null);

        assertTrue(u1.toString().contains("529.***.***-25"));
        assertFalse(u1.toString().contains("52998224725"));
        assertEquals(u1, u2);
        assertEquals(u1.hashCode(), u2.hashCode());
    }
}
