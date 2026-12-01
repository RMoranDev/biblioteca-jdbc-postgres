package com.biblioteca.ui;

import com.biblioteca.exception.DAOException;
import com.biblioteca.exception.EmprestimoNaoEncontradoException;
import com.biblioteca.exception.ExemplarNaoEncontradoException;
import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.exception.UsuarioNaoEncontradoException;

import java.util.Collection;
import java.util.Scanner;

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

    static void exibirLista(String titulo, Collection<?> itens) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
        if (itens.isEmpty()) {
            aviso("Nenhum registro encontrado.");
            return;
        }
        itens.forEach(System.out::println);
        System.out.println("Total: " + itens.size());
    }

    static void exibirResultado(String titulo, Object resultado) {
        System.out.println();
        System.out.println("--- " + titulo + " ---");
        System.out.println(resultado);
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
        if (excecao instanceof DAOException) {
            erro("Não foi possível acessar os dados no momento. Tente novamente.");
            return;
        }
        if (excecao instanceof IllegalArgumentException) {
            erro(excecao.getMessage());
            return;
        }
        if (excecao instanceof RegraNegocioException
                || excecao instanceof LivroNaoEncontradoException
                || excecao instanceof UsuarioNaoEncontradoException
                || excecao instanceof ExemplarNaoEncontradoException
                || excecao instanceof EmprestimoNaoEncontradoException) {
            aviso(excecao.getMessage());
            return;
        }

        erro("Ocorreu um erro inesperado. A operação não foi concluída.");
        excecao.printStackTrace(System.err);
    }

    private static String lerLinha(Scanner scanner, String mensagem) {
        System.out.print(mensagem);
        return scanner.nextLine().trim();
    }
}
