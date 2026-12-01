package com.biblioteca.ui;

import com.biblioteca.model.Livro;
import com.biblioteca.service.LivroService;
import java.util.Scanner;

public class MenuLivro {
    private final Scanner scanner;
    private final LivroService livroService;

    public MenuLivro(Scanner scanner, LivroService livroService) {
        this.scanner = scanner;
        this.livroService = livroService;
    }

    public void iniciar() {
        int opcao;
        do {
            exibirMenu();
            opcao = LeitorConsole.lerOpcao(scanner, "Escolha uma opção: ", 0, 5);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> LeitorConsole.exibirLista("LIVROS", livroService.buscarTodos());
                    case 3 -> LeitorConsole.exibirResultado("LIVRO", livroService.buscarPorId(lerId()));
                    case 4 -> atualizar();
                    case 5 -> excluir();
                    case 0 -> { }
                    default -> throw new IllegalStateException("Opção já validada.");
                }
            } catch (RuntimeException e) {
                LeitorConsole.tratarErro(e);
            }
        } while (opcao != 0);
    }

    private void cadastrar() {
        LeitorConsole.sucesso("Livro cadastrado: " + livroService.cadastrar(lerDadosLivro()));
    }

    private void atualizar() {
        Long id = lerId();
        Livro livro = lerDadosLivro();
        livro.setId(id);
        livroService.atualizar(livro);
        LeitorConsole.sucesso("Livro atualizado.");
    }

    private Livro lerDadosLivro() {
        return new Livro(LeitorConsole.lerTexto(scanner, "Título: "),
                LeitorConsole.lerTexto(scanner, "Autor: "),
                LeitorConsole.lerTexto(scanner, "ISBN: "),
                LeitorConsole.lerInteiro(scanner, "Ano de publicação: "),
                LeitorConsole.lerTexto(scanner, "Categoria: "));
    }

    private void excluir() {
        Long id = lerId();
        if (!LeitorConsole.confirmar(scanner, "Confirma a exclusão do livro ID " + id + "?")) {
            LeitorConsole.aviso("Exclusão cancelada.");
            return;
        }
        livroService.deletar(id);
        LeitorConsole.sucesso("Livro excluído.");
    }

    private Long lerId() {
        return LeitorConsole.lerId(scanner, "ID: ");
    }

    private void exibirMenu() {
        LeitorConsole.exibirMenu("LIVROS",
                "1 - Cadastrar", "2 - Listar", "3 - Buscar por ID", "4 - Atualizar",
                "5 - Excluir", "0 - Voltar ao menu principal");
    }
}
