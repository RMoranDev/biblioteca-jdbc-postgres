package com.biblioteca.ui;

import com.biblioteca.service.EmprestimoService;
import java.util.Scanner;

public class MenuEmprestimo {
    private final Scanner scanner;
    private final EmprestimoService emprestimoService;

    public MenuEmprestimo(Scanner scanner, EmprestimoService emprestimoService) {
        this.scanner = scanner;
        this.emprestimoService = emprestimoService;
    }

    public void iniciar() {
        int opcao;
        do {
            exibirMenu();
            opcao = LeitorConsole.lerOpcao(scanner, "Escolha uma opção: ", 0, 6);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> LeitorConsole.exibirLista("EMPRÉSTIMOS", emprestimoService.listarTodos());
                    case 3 -> LeitorConsole.exibirResultado("EMPRÉSTIMO", emprestimoService.buscarPorId(lerId()));
                    case 4 -> devolver();
                    case 5 -> renovar();
                    case 6 -> cancelar();
                    case 0 -> { }
                    default -> throw new IllegalStateException("Opção já validada.");
                }
            } catch (RuntimeException e) {
                LeitorConsole.tratarErro(e);
            }
        } while (opcao != 0);
    }

    private void cadastrar() {
        Long usuarioId = LeitorConsole.lerId(scanner, "ID do usuário: ");
        Long exemplarId = LeitorConsole.lerId(scanner, "ID do exemplar: ");
        LeitorConsole.sucesso("Empréstimo registrado: " + emprestimoService.cadastrar(usuarioId, exemplarId));
    }

    private void devolver() {
        LeitorConsole.sucesso("Empréstimo devolvido: " + emprestimoService.devolver(lerId()));
    }

    private void renovar() {
        LeitorConsole.sucesso("Empréstimo renovado: " + emprestimoService.renovar(lerId()));
    }

    private void cancelar() {
        Long id = lerId();
        if (!LeitorConsole.confirmar(scanner, "Confirma o cancelamento do empréstimo ID " + id + "?")) {
            LeitorConsole.aviso("Cancelamento cancelado.");
            return;
        }
        LeitorConsole.sucesso("Empréstimo cancelado: " + emprestimoService.cancelar(id));
    }

    private Long lerId() {
        return LeitorConsole.lerId(scanner, "ID: ");
    }

    private void exibirMenu() {
        LeitorConsole.exibirMenu("EMPRÉSTIMOS",
                "1 - Registrar empréstimo", "2 - Listar", "3 - Buscar por ID", "4 - Devolver",
                "5 - Renovar", "6 - Cancelar", "0 - Voltar ao menu principal");
    }
}
