package com.biblioteca.service;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.exception.EmprestimoNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusExemplar;
import com.biblioteca.model.Usuario;

public class EmprestimoService {

    private static final int PRAZO_PADRAO_DIAS = 7;
    private static final int DIAS_RENOVACAO = 7;

    private final EmprestimoDAO emprestimoDAO;
    private final ExemplarService exemplarService;
    private final UsuarioService usuarioService;

    public EmprestimoService(EmprestimoDAO emprestimoDAO, ExemplarService exemplarService,
            UsuarioService usuarioService) {
        this.emprestimoDAO = Objects.requireNonNull(emprestimoDAO, "EmprestimoDAO não pode ser nulo.");
        this.exemplarService = Objects.requireNonNull(exemplarService, "ExemplarService não pode ser nulo.");
        this.usuarioService = Objects.requireNonNull(usuarioService, "UsuarioService não pode ser nulo.");
    }

    public Emprestimo buscarPorId(Long id) {
        Objects.requireNonNull(id, "ID não pode ser nulo.");

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID deve ser maior que zero.");
        }

        return this.emprestimoDAO.buscarPorId(id)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException(id));
    }

    public List<Emprestimo> listarTodos() {
        return emprestimoDAO.buscarTodos();
    }

    public Emprestimo cadastrar(Long usuarioId, Long exemplarId) {
        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        if (!usuario.isAtivo()) {
            throw new RegraNegocioException("Usuários inativos não podem realizar empréstimos.");
        }

        if (emprestimoDAO.existeEmprestimoEmAbertoPorUsuario(usuarioId)) {
            throw new RegraNegocioException("O usuário já possui um empréstimo em aberto.");
        }

        Exemplar exemplar = exemplarService.buscarPorId(exemplarId);
        validarDisponibilidade(exemplar);

        LocalDate dataPrevistaDevolucao = LocalDate.now().plusDays(PRAZO_PADRAO_DIAS);

        Emprestimo novoEmprestimo = new Emprestimo(
                exemplar, usuario, dataPrevistaDevolucao);

        Emprestimo registrado = emprestimoDAO.registrarComExemplarDisponivel(novoEmprestimo);
        exemplar.setStatus(StatusExemplar.EMPRESTADO);
        return registrado;
    }

    public Emprestimo devolver(Long emprestimoId) {
        Emprestimo emprestimo = buscarPorId(emprestimoId);

        emprestimo.registrarDevolucao(OffsetDateTime.now());

        if (!emprestimoDAO.finalizarComExemplarDisponivel(emprestimo)) {
            throw new RegraNegocioException(
                    "O empréstimo ou o exemplar mudou de estado durante a devolução.");
        }
        emprestimo.getExemplar().setStatus(StatusExemplar.DISPONIVEL);
        return emprestimo;
    }

    public Emprestimo renovar(Long emprestimoId) {
        Emprestimo emprestimo = buscarPorId(emprestimoId);

        if (emprestimo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException(
                    "Só é possível renovar empréstimos ativos.");
        }

        if (emprestimo.isAtrasado()) {
            throw new RegraNegocioException("Empréstimo atrasado não pode ser renovado.");
        }

        LocalDate novaData = emprestimo.getDataPrevistaDevolucao()
                .plusDays(DIAS_RENOVACAO);

        emprestimo.setDataPrevistaDevolucao(novaData);

        if (!emprestimoDAO.atualizar(emprestimo)) {
            throw new EmprestimoNaoEncontradoException(emprestimoId);
        }
        return emprestimo;
    }

    public Emprestimo cancelar(Long emprestimoId) {
        Emprestimo emprestimo = buscarPorId(emprestimoId);

        emprestimo.cancelar();
        if (!emprestimoDAO.finalizarComExemplarDisponivel(emprestimo)) {
            throw new RegraNegocioException(
                    "O empréstimo ou o exemplar mudou de estado durante o cancelamento.");
        }
        emprestimo.getExemplar().setStatus(StatusExemplar.DISPONIVEL);
        return emprestimo;
    }

    private void validarDisponibilidade(Exemplar exemplar) {
        if (exemplar.getStatus() != StatusExemplar.DISPONIVEL) {
            throw new RegraNegocioException(
                    "O exemplar não está disponível para empréstimo.");
        }
    }
}
