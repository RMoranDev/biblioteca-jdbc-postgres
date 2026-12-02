package com.biblioteca.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.exception.UsuarioNaoEncontradoException;
import com.biblioteca.model.Usuario;
import com.biblioteca.util.CpfValidator;

public class UsuarioService {

    private final UsuarioDAO usuarioDAO;
    private final EmprestimoDAO emprestimoDAO;

    public UsuarioService(UsuarioDAO usuarioDAO, EmprestimoDAO emprestimoDAO) {
        this.usuarioDAO = Objects.requireNonNull(
                usuarioDAO, "UsuarioDAO não pode ser nulo.");
        this.emprestimoDAO = Objects.requireNonNull(
                emprestimoDAO, "EmprestimoDAO não pode ser nulo.");
    }

    public Usuario buscarPorId(Long id) {
        validarId(id);

        return usuarioDAO.buscarPorId(id)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(id));
    }

    public Usuario cadastrar(Usuario usuario) {
        Objects.requireNonNull(
                usuario, "Usuário não pode ser nulo.");

        String cpf = validarCpf(usuario.getCpf());
        String email = Usuario.normalizarEmail(usuario.getEmail());
        usuario.setCpf(cpf);
        usuario.setEmail(email);

        if (usuarioDAO.buscarPorCpf(cpf).isPresent()) {
            throw new RegraNegocioException(
                    "Já existe um usuário cadastrado com este CPF.");
        }

        if (usuarioDAO.buscarPorEmail(email).isPresent()) {
            throw new RegraNegocioException(
                    "Já existe um usuário cadastrado com este e-mail.");
        }

        return usuarioDAO.salvar(usuario);
    }

    public Optional<Usuario> buscarPorCpf(String cpf) {
        return usuarioDAO.buscarPorCpf(validarCpf(cpf));
    }

    public List<Usuario> buscarTodos() {
        return usuarioDAO.buscarTodos();
    }

    public void atualizar(Usuario usuario) {
        Objects.requireNonNull(
                usuario, "Usuário não pode ser nulo.");

        validarId(usuario.getId());

        String cpf = validarCpf(usuario.getCpf());
        String email = Usuario.normalizarEmail(usuario.getEmail());
        usuario.setCpf(cpf);
        usuario.setEmail(email);

        buscarPorId(usuario.getId());

        Optional<Usuario> usuarioComMesmoCpf = usuarioDAO.buscarPorCpf(cpf);
        if (usuarioComMesmoCpf.isPresent()
                && !usuarioComMesmoCpf.get().getId().equals(usuario.getId())) {
            throw new RegraNegocioException(
                    "O CPF informado já está cadastrado.");
        }

        Optional<Usuario> usuarioComMesmoEmail = usuarioDAO.buscarPorEmail(email);
        if (usuarioComMesmoEmail.isPresent()
                && !usuarioComMesmoEmail.get().getId().equals(usuario.getId())) {
            throw new RegraNegocioException(
                    "O e-mail informado já está cadastrado.");
        }

        if (!usuarioDAO.atualizar(usuario)) {
            throw new UsuarioNaoEncontradoException(usuario.getId());
        }
    }

    public void deletar(Long id) {
        validarId(id);

        buscarPorId(id);

        if (emprestimoDAO.existeEmprestimoPorUsuario(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir um usuário que possui histórico de empréstimos.");
        }

        if (!usuarioDAO.deletar(id)) {
            throw new UsuarioNaoEncontradoException(id);
        }
    }

    private void validarId(Long id) {
        Objects.requireNonNull(id, "ID não pode ser nulo.");

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID deve ser maior que zero.");
        }
    }

    private String validarCpf(String cpf) {
        if (!CpfValidator.isValid(cpf)) {
            throw new IllegalArgumentException(
                    "CPF inválido.");
        }

        return CpfValidator.apenasDigitos(cpf);
    }
}
