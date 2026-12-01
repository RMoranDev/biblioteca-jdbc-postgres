package com.biblioteca.ui;

import com.biblioteca.model.Usuario;
import com.biblioteca.service.UsuarioService;
import java.util.Scanner;

public class MenuUsuario {
    private final Scanner scanner;
    private final UsuarioService usuarioService;

    public MenuUsuario(Scanner scanner, UsuarioService usuarioService) {
        this.scanner = scanner;
        this.usuarioService = usuarioService;
    }

    public void iniciar() {
        int opcao;
        do {
            exibirMenu();
            opcao = LeitorConsole.lerOpcao(scanner, "Escolha uma opção: ", 0, 5);
            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> LeitorConsole.exibirLista("USUÁRIOS", usuarioService.buscarTodos());
                    case 3 -> LeitorConsole.exibirResultado("USUÁRIO", usuarioService.buscarPorId(lerId()));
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
        Usuario usuario = new Usuario(LeitorConsole.lerTexto(scanner, "Nome: "),
                LeitorConsole.lerTexto(scanner, "CPF: "),
                LeitorConsole.lerTexto(scanner, "E-mail: "),
                LeitorConsole.lerTextoOpcional(scanner, "Telefone: "));
        LeitorConsole.sucesso("Usuário cadastrado: " + usuarioService.cadastrar(usuario));
    }

    private void atualizar() {
        Usuario usuario = usuarioService.buscarPorId(lerId());
        usuario.setNome(LeitorConsole.lerTexto(scanner, "Nome: "));
        usuario.setEmail(LeitorConsole.lerTexto(scanner, "E-mail: "));
        usuario.setTelefone(LeitorConsole.lerTextoOpcional(scanner, "Telefone: "));
        usuario.setAtivo(LeitorConsole.lerBooleano(scanner, "Usuário ativo (s/n): "));
        usuarioService.atualizar(usuario);
        LeitorConsole.sucesso("Usuário atualizado.");
    }

    private void excluir() {
        Long id = lerId();
        if (!LeitorConsole.confirmar(scanner, "Confirma a exclusão do usuário ID " + id + "?")) {
            LeitorConsole.aviso("Exclusão cancelada.");
            return;
        }
        usuarioService.deletar(id);
        LeitorConsole.sucesso("Usuário excluído.");
    }

    private Long lerId() {
        return LeitorConsole.lerId(scanner, "ID: ");
    }

    private void exibirMenu() {
        LeitorConsole.exibirMenu("USUÁRIOS",
                "1 - Cadastrar", "2 - Listar", "3 - Buscar por ID", "4 - Atualizar",
                "5 - Excluir", "0 - Voltar ao menu principal");
    }
}
