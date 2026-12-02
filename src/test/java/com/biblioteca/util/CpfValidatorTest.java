package com.biblioteca.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("CpfValidator")
class CpfValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "52998224725",
            "529.982.247-25",
            "11144477735",
            "111.444.777-35",
            "39053344705",
            "390.533.447-05"
    })
    @DisplayName("aceita CPFs válidos com e sem máscara")
    void aceitaCpfsValidos(String cpf) {
        assertTrue(CpfValidator.isValid(cpf));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",
            "11111111111",
            "111.111.111-11",
            "000.000.000-00",
            "52998224726",
            "52998224715",
            "5299822472",
            "529.982.24725",
            "529a8224725"
    })
    @DisplayName("rejeita CPFs inválidos")
    void rejeitaCpfsInvalidos(String cpf) {
        assertFalse(CpfValidator.isValid(cpf));
    }

    @Test
    @DisplayName("remove caracteres não numéricos em apenasDigitos")
    void apenasDigitos() {
        assertEquals("52998224725", CpfValidator.apenasDigitos("529.982.247-25"));
        assertEquals("", CpfValidator.apenasDigitos(null));
    }

    @Test
    @DisplayName("formata e mascara CPF de 11 dígitos")
    void formataEMascara() {
        assertEquals("529.982.247-25", CpfValidator.formatar("52998224725"));
        assertEquals("529.***.***-25", CpfValidator.mascarar("52998224725"));
        assertThrows(IllegalArgumentException.class, () -> CpfValidator.formatar("123"));
    }
}
