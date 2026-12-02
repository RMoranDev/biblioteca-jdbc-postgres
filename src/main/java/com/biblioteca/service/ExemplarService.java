package com.biblioteca.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.ExemplarDAO;
import com.biblioteca.exception.ExemplarNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusExemplar;

public class ExemplarService {

    private final ExemplarDAO exemplarDAO;
    private final LivroService livroService;
    private final EmprestimoDAO emprestimoDAO;

    public ExemplarService(ExemplarDAO exemplarDAO,
            LivroService livroService,
            EmprestimoDAO emprestimoDAO) {
        this.exemplarDAO = Objects.requireNonNull(exemplarDAO, "ExemplarDAO não pode ser nulo.");
        this.livroService = Objects.requireNonNull(livroService, "LivroService não pode ser nulo.");
        this.emprestimoDAO = Objects.requireNonNull(emprestimoDAO, "EmprestimoDAO não pode ser nulo.");
    }

    public Exemplar buscarPorId(Long id) {
        Objects.requireNonNull(id, "ID não pode ser nulo.");

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID deve ser maior que zero.");
        }

        return this.exemplarDAO.buscarPorId(id)
                .orElseThrow(() -> new ExemplarNaoEncontradoException(id));
    }

    public List<Exemplar> buscarTodos() {
        return exemplarDAO.buscarTodos();
    }

    public Exemplar cadastrar(Exemplar exemplar) {
        Objects.requireNonNull(exemplar, "Exemplar não pode ser nulo.");

        String codigo = Exemplar.normalizarCodigoPatrimonio(exemplar.getCodigoPatrimonio());

        if (exemplarDAO.buscarPorCodigoPatrimonio(codigo).isPresent()) {
            throw new RegraNegocioException("Já existe um exemplar com este código de patrimônio.");
        }

        Livro livro = livroService.buscarPorId(exemplar.getLivroId());
        exemplar.setLivro(livro);
        exemplar.setCodigoPatrimonio(codigo);

        return this.exemplarDAO.salvar(exemplar);
    }

    public void atualizar(Exemplar exemplar) {
        Objects.requireNonNull(exemplar, "Exemplar não pode ser nulo.");

        String codigo = Exemplar.normalizarCodigoPatrimonio(exemplar.getCodigoPatrimonio());

        Exemplar existente = buscarPorId(exemplar.getId());

        Optional<Exemplar> outroExemplar = exemplarDAO.buscarPorCodigoPatrimonio(codigo);

        if (outroExemplar.isPresent()
                && !outroExemplar.get().getId().equals(exemplar.getId())) {
            throw new RegraNegocioException(
                    "O código de patrimônio já pertence a outro exemplar.");
        }

        existente.setCodigoPatrimonio(codigo);
        existente.setObservacoes(exemplar.getObservacoes());

        if (!this.exemplarDAO.atualizar(existente)) {
            throw new ExemplarNaoEncontradoException(existente.getId());
        }
    }

    public void deletar(Long id) {
        Exemplar exemplar = buscarPorId(id);

        if (exemplar.getStatus() == StatusExemplar.EMPRESTADO) {
            throw new RegraNegocioException(
                    "Não é possível excluir um exemplar emprestado.");
        }

        if (emprestimoDAO.existeEmprestimoPorExemplar(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir um exemplar que possui histórico de empréstimos.");
        }

        if (!this.exemplarDAO.deletar(id)) {
            throw new ExemplarNaoEncontradoException(id);
        }
    }

    public void marcarComoPerdido(Long id) {
        Exemplar exemplar = buscarPorId(id);

        if (exemplar.getStatus() != StatusExemplar.DISPONIVEL) {
            throw new RegraNegocioException(
                    "Apenas exemplares disponíveis podem ser marcados como perdidos. "
                            + "Status atual: " + exemplar.getStatus() + ".");
        }

        exemplar.setStatus(StatusExemplar.PERDIDO);
        if (!this.exemplarDAO.atualizar(exemplar)) {
            throw new ExemplarNaoEncontradoException(id);
        }
    }
}
