package com.biblioteca.dao;

import java.util.List;
import java.util.Optional;

import com.biblioteca.model.Emprestimo;

public interface EmprestimoDAO {

    Emprestimo salvar(Emprestimo emprestimo);

    Optional<Emprestimo> buscarPorId(Long id);

    List<Emprestimo> buscarTodos();

    boolean atualizar(Emprestimo emprestimo);

    boolean deletar(Long id);

    boolean existeEmprestimoEmAbertoPorUsuario(Long usuarioId);

    boolean existeEmprestimoPorExemplar(Long exemplarId);

    boolean existeEmprestimoAtivoPorExemplar(Long exemplarId);
}
