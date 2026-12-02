package com.biblioteca.service;

import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.dao.ExemplarDAO;
import com.biblioteca.dao.LivroDAO;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusExemplar;
import com.biblioteca.model.Usuario;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class InMemoryDAOs {

    private InMemoryDAOs() {
    }

    static class FakeLivroDAO implements LivroDAO {
        private final Map<Long, Livro> dados = new LinkedHashMap<>();
        private long sequencia = 1L;

        @Override
        public Livro salvar(Livro livro) {
            livro.setId(sequencia++);
            dados.put(livro.getId(), livro);
            return livro;
        }

        @Override
        public Optional<Livro> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public Optional<Livro> buscarPorIsbn(String isbn) {
            return dados.values().stream()
                    .filter(l -> l.getIsbn().equals(isbn))
                    .findFirst();
        }

        @Override
        public List<Livro> buscarTodos() {
            return new ArrayList<>(dados.values());
        }

        @Override
        public boolean atualizar(Livro livro) {
            if (!dados.containsKey(livro.getId())) {
                return false;
            }
            dados.put(livro.getId(), livro);
            return true;
        }

        @Override
        public boolean deletar(Long id) {
            return dados.remove(id) != null;
        }
    }

    static class FakeUsuarioDAO implements UsuarioDAO {
        private final Map<Long, Usuario> dados = new LinkedHashMap<>();
        private long sequencia = 1L;

        @Override
        public Usuario salvar(Usuario usuario) {
            usuario.setId(sequencia++);
            dados.put(usuario.getId(), usuario);
            return usuario;
        }

        @Override
        public Optional<Usuario> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public Optional<Usuario> buscarPorCpf(String cpf) {
            return dados.values().stream()
                    .filter(u -> u.getCpf().equals(cpf))
                    .findFirst();
        }

        @Override
        public Optional<Usuario> buscarPorEmail(String email) {
            return dados.values().stream()
                    .filter(u -> u.getEmail().equalsIgnoreCase(email))
                    .findFirst();
        }

        @Override
        public List<Usuario> buscarTodos() {
            return new ArrayList<>(dados.values());
        }

        @Override
        public boolean atualizar(Usuario usuario) {
            if (!dados.containsKey(usuario.getId())) {
                return false;
            }
            dados.put(usuario.getId(), usuario);
            return true;
        }

        @Override
        public boolean deletar(Long id) {
            return dados.remove(id) != null;
        }
    }

    static class FakeExemplarDAO implements ExemplarDAO {
        private final Map<Long, Exemplar> dados = new LinkedHashMap<>();
        private long sequencia = 1L;

        @Override
        public Exemplar salvar(Exemplar exemplar) {
            exemplar.setId(sequencia++);
            dados.put(exemplar.getId(), exemplar);
            return exemplar;
        }

        @Override
        public Optional<Exemplar> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public Optional<Exemplar> buscarPorCodigoPatrimonio(String codigoPatrimonio) {
            return dados.values().stream()
                    .filter(e -> e.getCodigoPatrimonio().equals(codigoPatrimonio))
                    .findFirst();
        }

        @Override
        public List<Exemplar> buscarPorLivro(Long livroId) {
            return dados.values().stream()
                    .filter(e -> livroId.equals(e.getLivroId()))
                    .toList();
        }

        @Override
        public List<Exemplar> buscarTodos() {
            return new ArrayList<>(dados.values());
        }

        @Override
        public boolean atualizar(Exemplar exemplar) {
            if (!dados.containsKey(exemplar.getId())) {
                return false;
            }
            dados.put(exemplar.getId(), exemplar);
            return true;
        }

        @Override
        public boolean deletar(Long id) {
            return dados.remove(id) != null;
        }

        @Override
        public boolean existePorLivro(Long livroId) {
            return dados.values().stream().anyMatch(e -> livroId.equals(e.getLivroId()));
        }
    }

    static class FakeEmprestimoDAO implements EmprestimoDAO {
        private final Map<Long, Emprestimo> dados = new LinkedHashMap<>();
        private long sequencia = 1L;

        @Override
        public Emprestimo registrarComExemplarDisponivel(Emprestimo emprestimo) {
            emprestimo.setId(sequencia++);
            emprestimo.getExemplar().setStatus(StatusExemplar.EMPRESTADO);
            dados.put(emprestimo.getId(), emprestimo);
            return emprestimo;
        }

        @Override
        public boolean finalizarComExemplarDisponivel(Emprestimo emprestimo) {
            if (!dados.containsKey(emprestimo.getId())) {
                return false;
            }
            emprestimo.getExemplar().setStatus(StatusExemplar.DISPONIVEL);
            dados.put(emprestimo.getId(), emprestimo);
            return true;
        }

        @Override
        public Optional<Emprestimo> buscarPorId(Long id) {
            return Optional.ofNullable(dados.get(id));
        }

        @Override
        public List<Emprestimo> buscarTodos() {
            return new ArrayList<>(dados.values());
        }

        @Override
        public boolean atualizar(Emprestimo emprestimo) {
            if (!dados.containsKey(emprestimo.getId())) {
                return false;
            }
            dados.put(emprestimo.getId(), emprestimo);
            return true;
        }

        @Override
        public boolean existeEmprestimoEmAbertoPorUsuario(Long usuarioId) {
            return dados.values().stream()
                    .anyMatch(e -> usuarioId.equals(e.getUsuarioId()) && e.getStatus() == StatusEmprestimo.ATIVO);
        }

        @Override
        public boolean existeEmprestimoPorUsuario(Long usuarioId) {
            return dados.values().stream().anyMatch(e -> usuarioId.equals(e.getUsuarioId()));
        }

        @Override
        public boolean existeEmprestimoPorExemplar(Long exemplarId) {
            return dados.values().stream().anyMatch(e -> exemplarId.equals(e.getExemplarId()));
        }
    }
}
