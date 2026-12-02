package com.biblioteca.dao;

import java.util.List;
import java.util.Optional;

import com.biblioteca.model.Emprestimo;

public interface EmprestimoDAO {

    Emprestimo registrarComExemplarDisponivel(Emprestimo emprestimo);

    boolean finalizarComExemplarDisponivel(Emprestimo emprestimo);

    Optional<Emprestimo> buscarPorId(Long id);

    List<Emprestimo> buscarTodos();

    boolean atualizar(Emprestimo emprestimo);

    boolean existeEmprestimoEmAbertoPorUsuario(Long usuarioId);

    boolean existeEmprestimoPorUsuario(Long usuarioId);

    boolean existeEmprestimoPorExemplar(Long exemplarId);
}
