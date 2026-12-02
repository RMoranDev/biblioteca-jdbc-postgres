package com.biblioteca.ui;

import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.service.ExemplarService;
import com.biblioteca.service.LivroService;

import java.util.Scanner;

public class MenuExemplar {
    private final Scanner scanner;
    private final ExemplarService exemplarService;
    private final LivroService livroService;

    public MenuExemplar(Scanner scanner, ExemplarService exemplarService, LivroService livroService) {
        this.scanner = scanner;
        this.exemplarService = exemplarService;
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
                    case 2 -> LeitorConsole.exibirLista("EXEMPLARES", exemplarService.buscarTodos(), MenuExemplar::formatar);
                    case 3 -> LeitorConsole.exibirResultado("EXEMPLAR", formatar(exemplarService.buscarPorId(lerId())));
                    case 4 -> atualizar();
                    case 5 -> excluir();
                    case 6 -> marcarComoPerdido();
                    case 0 -> { }
                    default -> throw new IllegalStateException("Opção já validada.");
                }
            } catch (RuntimeException e) {
                LeitorConsole.tratarErro(e);
            }
        } while (opcao != 0);
    }

    private void cadastrar() {
        Long livroId = LeitorConsole.lerId(scanner, "ID do livro: ");
        Livro livro = livroService.buscarPorId(livroId);
        Exemplar exemplar = new Exemplar(
                livro,
                LeitorConsole.lerTexto(scanner, "Código de patrimônio: "),
                LeitorConsole.lerTextoOpcional(scanner, "Observações: "));
        LeitorConsole.sucesso("Exemplar cadastrado: " + formatar(exemplarService.cadastrar(exemplar)));
    }

    private void atualizar() {
        Exemplar atual = exemplarService.buscarPorId(lerId());
        atual.setCodigoPatrimonio(LeitorConsole.lerTexto(scanner, "Código de patrimônio: "));
        atual.setObservacoes(LeitorConsole.lerTextoOpcional(scanner, "Observações: "));
        exemplarService.atualizar(atual);
        LeitorConsole.sucesso("Exemplar atualizado.");
    }

    private void excluir() {
        Long id = lerId();
        if (!LeitorConsole.confirmar(scanner, "Confirma a exclusão do exemplar ID " + id + "?")) {
            LeitorConsole.aviso("Exclusão cancelada.");
            return;
        }
        exemplarService.deletar(id);
        LeitorConsole.sucesso("Exemplar excluído.");
    }

    private void marcarComoPerdido() {
        exemplarService.marcarComoPerdido(lerId());
        LeitorConsole.sucesso("Exemplar marcado como perdido.");
    }

    private Long lerId() {
        return LeitorConsole.lerId(scanner, "ID: ");
    }

    private void exibirMenu() {
        LeitorConsole.exibirMenu("EXEMPLARES",
                "1 - Cadastrar",
                "2 - Listar",
                "3 - Buscar por ID",
                "4 - Atualizar",
                "5 - Excluir",
                "6 - Marcar como perdido",
                "0 - Voltar ao menu principal");
    }

    private static String formatar(Exemplar exemplar) {
        String titulo = exemplar.getLivro() != null ? exemplar.getLivro().getTitulo() : "-";
        String obs = exemplar.getObservacoes() != null ? " | Obs: " + exemplar.getObservacoes() : "";
        return "ID: %d | Patrimônio: %s | Livro: %s | Status: %s%s".formatted(
                exemplar.getId(),
                exemplar.getCodigoPatrimonio(),
                titulo,
                exemplar.getStatus(),
                obs);
    }
}
