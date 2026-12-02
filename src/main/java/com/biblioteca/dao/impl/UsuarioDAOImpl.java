package com.biblioteca.dao.impl;

import java.sql.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.biblioteca.config.ConnectionFactory;
import com.biblioteca.dao.UsuarioDAO;
import com.biblioteca.exception.DAOException;
import com.biblioteca.model.Usuario;

public class UsuarioDAOImpl implements UsuarioDAO {

    private static final String SELECT_USUARIO = """
            SELECT
                id,
                nome,
                cpf,
                email,
                telefone,
                ativo,
                criado_em,
                atualizado_em
            FROM usuarios
            """;

    @Override
    public Usuario salvar(Usuario usuario) {
        String sql = """
                INSERT INTO usuarios (
                    nome,
                    cpf,
                    email,
                    telefone
                ) VALUES (?, ?, ?, ?)
                RETURNING id, criado_em, atualizado_em
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCpf());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getTelefone());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario.setId(rs.getLong("id"));
                    usuario.setCriadoEm(
                            rs.getObject("criado_em", OffsetDateTime.class));
                    usuario.setAtualizadoEm(
                            rs.getObject("atualizado_em", OffsetDateTime.class));
                } else {
                    throw new DAOException(
                            "Não foi possível recuperar os dados do usuário cadastrado.");
                }
            }

            return usuario;

        } catch (SQLException e) {
            throw new DAOException("Erro ao salvar usuário na base de dados.", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorId(Long id) {
        String sql = SELECT_USUARIO + " WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extrairUsuario(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar usuário pelo ID: " + id, e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorCpf(String cpf) {
        String sql = SELECT_USUARIO + " WHERE cpf = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, cpf);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extrairUsuario(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar usuário pelo CPF no banco de dados.", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorEmail(String email) {
        String sql = SELECT_USUARIO + " WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extrairUsuario(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar usuário pelo e-mail no banco de dados.", e);
        }
    }

    @Override
    public List<Usuario> buscarTodos() {
        List<Usuario> usuarios = new ArrayList<>();

        String sql = SELECT_USUARIO + " ORDER BY id";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                usuarios.add(extrairUsuario(rs));
            }

            return usuarios;

        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar usuários no banco de dados.", e);
        }
    }

    @Override
    public boolean atualizar(Usuario usuario) {
        String sql = """
                UPDATE usuarios
                SET nome = ?,
                    cpf = ?,
                    email = ?,
                    telefone = ?,
                    ativo = ?
                WHERE id = ?
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usuario.getNome());
            ps.setString(2, usuario.getCpf());
            ps.setString(3, usuario.getEmail());
            ps.setString(4, usuario.getTelefone());
            ps.setBoolean(5, usuario.isAtivo());
            ps.setLong(6, usuario.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar usuário no banco de dados.", e);
        }
    }

    @Override
    public boolean deletar(Long id) {
        String sql = """
                DELETE FROM usuarios
                WHERE id = ?
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DAOException("Erro ao apagar usuário no banco de dados.", e);
        }
    }

    private Usuario extrairUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getLong("id"),
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("email"),
                rs.getString("telefone"),
                rs.getBoolean("ativo"),
                rs.getObject("criado_em", OffsetDateTime.class),
                rs.getObject("atualizado_em", OffsetDateTime.class));
    }
}
