package com.biblioteca.ui;

import com.biblioteca.model.Livro;
import com.biblioteca.service.LivroService;

import java.util.Optional;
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
            opcao = LeitorConsole.lerOpcao(scanner, "Escolha uma opção: ", 0, 6);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> LeitorConsole.exibirLista("LIVROS", livroService.buscarTodos(), MenuLivro::formatar);
                    case 3 -> LeitorConsole.exibirResultado("LIVRO", formatar(livroService.buscarPorId(lerId())));
                    case 4 -> buscarPorIsbn();
                    case 5 -> atualizar();
                    case 6 -> excluir();
                    case 0 -> { }
                    default -> throw new IllegalStateException("Opção já validada.");
                }
            } catch (RuntimeException e) {
                LeitorConsole.tratarErro(e);
            }
        } while (opcao != 0);
    }

    private void cadastrar() {
        Livro livro = new Livro(
                LeitorConsole.lerTexto(scanner, "Título: "),
                LeitorConsole.lerTexto(scanner, "Autor: "),
                LeitorConsole.lerTexto(scanner, "ISBN: "),
                LeitorConsole.lerInteiro(scanner, "Ano de publicação: "),
                LeitorConsole.lerTexto(scanner, "Categoria: "));
        LeitorConsole.sucesso("Livro cadastrado: " + formatar(livroService.cadastrar(livro)));
    }

    private void buscarPorIsbn() {
        String isbn = LeitorConsole.lerTexto(scanner, "ISBN: ");
        Optional<Livro> livro = livroService.buscarPorIsbn(isbn);
        if (livro.isPresent()) {
            LeitorConsole.exibirResultado("LIVRO", formatar(livro.get()));
        } else {
            LeitorConsole.aviso("Nenhum livro encontrado com o ISBN informado.");
        }
    }

    private void atualizar() {
        Livro livro = livroService.buscarPorId(lerId());
        livro.setTitulo(LeitorConsole.lerTexto(scanner, "Título: "));
        livro.setAutor(LeitorConsole.lerTexto(scanner, "Autor: "));
        livro.setIsbn(LeitorConsole.lerTexto(scanner, "ISBN: "));
        livro.setAnoPublicacao(LeitorConsole.lerInteiro(scanner, "Ano de publicação: "));
        livro.setCategoria(LeitorConsole.lerTexto(scanner, "Categoria: "));
        livroService.atualizar(livro);
        LeitorConsole.sucesso("Livro atualizado.");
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
                "1 - Cadastrar",
                "2 - Listar",
                "3 - Buscar por ID",
                "4 - Buscar por ISBN",
                "5 - Atualizar",
                "6 - Excluir",
                "0 - Voltar ao menu principal");
    }

    private static String formatar(Livro livro) {
        return "ID: %d | %s - %s | ISBN: %s | Ano: %d | Categoria: %s".formatted(
                livro.getId(),
                livro.getTitulo(),
                livro.getAutor(),
                livro.getIsbn(),
                livro.getAnoPublicacao(),
                livro.getCategoria());
    }
}
