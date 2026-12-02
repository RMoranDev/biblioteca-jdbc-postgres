package com.biblioteca.ui;

import com.biblioteca.exception.DAOException;
import com.biblioteca.exception.EntidadeNaoEncontradaException;
import com.biblioteca.exception.RegraNegocioException;

import java.util.Collection;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

final class LeitorConsole {
    private LeitorConsole() {
    }

    static int lerOpcao(Scanner scanner, String mensagem, int menorOpcao, int maiorOpcao) {
        while (true) {
            int opcao = lerInteiro(scanner, mensagem);
            if (opcao >= menorOpcao && opcao <= maiorOpcao) {
                return opcao;
            }
            aviso("Opção inexistente. Escolha uma das opções exibidas.");
        }
    }

    static int lerInteiro(Scanner scanner, String mensagem) {
        while (true) {
            String valor = lerLinha(scanner, mensagem);
            if (valor.isEmpty()) {
                erro("Informe um número.");
                continue;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                erro("Valor inválido. Informe um número inteiro.");
            }
        }
    }

    static Long lerId(Scanner scanner, String mensagem) {
        while (true) {
            String valor = lerLinha(scanner, mensagem);
            try {
                long id = Long.parseLong(valor);
                if (id > 0) {
                    return id;
                }
                erro("O ID deve ser maior que zero.");
            } catch (NumberFormatException e) {
                erro("ID inválido. Informe um número inteiro maior que zero.");
            }
        }
    }

    static String lerTexto(Scanner scanner, String mensagem) {
        while (true) {
            String texto = lerLinha(scanner, mensagem);
            if (!texto.isEmpty()) {
                return texto;
            }
            erro("Este campo é obrigatório.");
        }
    }

    static String lerTextoOpcional(Scanner scanner, String mensagem) {
        String texto = lerLinha(scanner, mensagem);
        return texto.isEmpty() ? null : texto;
    }

    static boolean lerBooleano(Scanner scanner, String mensagem) {
        while (true) {
            String resposta = lerLinha(scanner, mensagem);
            if (resposta.equalsIgnoreCase("s")) {
                return true;
            }
            if (resposta.equalsIgnoreCase("n")) {
                return false;
            }
            erro("Resposta inválida. Informe 's' para sim ou 'n' para não.");
        }
    }

    static boolean confirmar(Scanner scanner, String mensagem) {
        return lerBooleano(scanner, mensagem + " (s/n): ");
    }

    static void exibirMenu(String titulo, String... opcoes) {
        System.out.println();
        System.out.println("========================================");
        System.out.println(" " + titulo);
        System.out.println("========================================");
        for (String opcao : opcoes) {
            System.out.println(opcao);
        }
        System.out.println("----------------------------------------");
    }

    static <T> void exibirLista(String titulo, Collection<T> itens, Function<T, String> formatador) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
        if (itens.isEmpty()) {
            aviso("Nenhum registro encontrado.");
            return;
        }
        itens.forEach(item -> System.out.println(formatador.apply(item)));
        System.out.println("Total: " + itens.size());
    }

    static void exibirResultado(String titulo, String textoFormatado) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
        System.out.println(textoFormatado);
    }

    static void sucesso(String mensagem) {
        System.out.println("[SUCESSO] " + mensagem);
    }

    static void aviso(String mensagem) {
        System.out.println("[AVISO] " + mensagem);
    }

    static void erro(String mensagem) {
        System.out.println("[ERRO] " + mensagem);
    }

    static void tratarErro(RuntimeException excecao) {
        switch (excecao) {
            case NoSuchElementException e -> throw e;
            case DAOException e -> {
                erro("Não foi possível acessar os dados no momento. Tente novamente.");
                System.err.println("[DAO] " + e.getMessage());
                if (e.getCause() != null) {
                    System.err.println("[DAO] Causa: " + e.getCause().getMessage());
                }
            }
            case IllegalArgumentException e -> erro(e.getMessage());
            case RegraNegocioException e -> aviso(e.getMessage());
            case EntidadeNaoEncontradaException e -> aviso(e.getMessage());
            default -> {
                erro("Ocorreu um erro inesperado. A operação não foi concluída.");
                excecao.printStackTrace(System.err);
            }
        }
    }

    private static String lerLinha(Scanner scanner, String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }
}
