package com.biblioteca.service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.biblioteca.dao.ExemplarDAO;
import com.biblioteca.dao.LivroDAO;
import com.biblioteca.exception.LivroNaoEncontradoException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.model.Livro;

public class LivroService {

    private final LivroDAO livroDAO;
    private final ExemplarDAO exemplarDAO;

    public LivroService(LivroDAO livroDAO, ExemplarDAO exemplarDAO) {
        this.livroDAO = Objects.requireNonNull(livroDAO, "LivroDAO não pode ser nulo.");
        this.exemplarDAO = Objects.requireNonNull(exemplarDAO, "ExemplarDAO não pode ser nulo.");
    }

    public Livro buscarPorId(Long id) {
        validarId(id);

        return livroDAO.buscarPorId(id)
                .orElseThrow(() -> new LivroNaoEncontradoException(id));
    }

    public Livro cadastrar(Livro livro) {
        Objects.requireNonNull(livro, "Livro não pode ser nulo.");

        String isbnNormalizado = Livro.normalizarIsbn(livro.getIsbn());
        livro.setIsbn(isbnNormalizado);

        if (livroDAO.buscarPorIsbn(isbnNormalizado).isPresent()) {
            throw new RegraNegocioException("Já existe um livro com este ISBN.");
        }

        return this.livroDAO.salvar(livro);
    }

    public Optional<Livro> buscarPorIsbn(String isbn) {
        return livroDAO.buscarPorIsbn(Livro.normalizarIsbn(isbn));
    }

    public List<Livro> buscarTodos() {
        return livroDAO.buscarTodos();
    }

    public void atualizar(Livro livro) {
        Objects.requireNonNull(livro, "Livro não pode ser nulo.");
        validarId(livro.getId());

        String isbnNormalizado = Livro.normalizarIsbn(livro.getIsbn());
        livro.setIsbn(isbnNormalizado);

        buscarPorId(livro.getId());

        Optional<Livro> livroComMesmoIsbn = livroDAO.buscarPorIsbn(isbnNormalizado);

        if (livroComMesmoIsbn.isPresent() && !livroComMesmoIsbn.get().getId().equals(livro.getId())) {
            throw new RegraNegocioException("O ISBN informado já está cadastrado.");
        }

        if (!livroDAO.atualizar(livro)) {
            throw new LivroNaoEncontradoException(livro.getId());
        }
    }

    public void deletar(Long id) {
        validarId(id);

        buscarPorId(id);

        if (exemplarDAO.existePorLivro(id)) {
            throw new RegraNegocioException(
                    "Não é possível excluir um livro que possui exemplares cadastrados.");
        }

        if (!livroDAO.deletar(id)) {
            throw new LivroNaoEncontradoException(id);
        }
    }

    private void validarId(Long id) {
        Objects.requireNonNull(id, "ID não pode ser nulo.");

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID deve ser maior que zero.");
        }
    }
}
