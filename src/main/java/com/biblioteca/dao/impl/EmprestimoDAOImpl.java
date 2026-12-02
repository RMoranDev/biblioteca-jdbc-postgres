package com.biblioteca.dao.impl;

import java.sql.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.biblioteca.config.ConnectionFactory;
import com.biblioteca.dao.EmprestimoDAO;
import com.biblioteca.exception.DAOException;
import com.biblioteca.exception.RegraNegocioException;
import com.biblioteca.exception.UsuarioNaoEncontradoException;
import com.biblioteca.model.Emprestimo;
import com.biblioteca.model.Exemplar;
import com.biblioteca.model.Livro;
import com.biblioteca.model.StatusEmprestimo;
import com.biblioteca.model.StatusExemplar;
import com.biblioteca.model.Usuario;

public class EmprestimoDAOImpl implements EmprestimoDAO {

    private static final String SELECT_EMPRESTIMO = """
            SELECT
                -- Empréstimo
                e.id AS emprestimo_id,
                e.data_emprestimo,
                e.data_prevista_devolucao,
                e.data_devolucao_efetiva,
                e.status AS emprestimo_status,
                e.multa_paga,
                e.criado_em AS emprestimo_criado_em,
                e.atualizado_em AS emprestimo_atualizado_em,

                -- Exemplar
                ex.id AS exemplar_id,
                ex.codigo_patrimonio,
                ex.status AS exemplar_status,
                ex.observacoes,
                ex.criado_em AS exemplar_criado_em,
                ex.atualizado_em AS exemplar_atualizado_em,

                -- Livro
                l.id AS livro_id,
                l.titulo AS livro_titulo,
                l.autor AS livro_autor,
                l.isbn AS livro_isbn,
                l.ano_publicacao AS livro_ano_publicacao,
                l.categoria AS livro_categoria,
                l.criado_em AS livro_criado_em,
                l.atualizado_em AS livro_atualizado_em,

                -- Usuário
                u.id AS usuario_id,
                u.nome AS usuario_nome,
                u.cpf AS usuario_cpf,
                u.email AS usuario_email,
                u.telefone AS usuario_telefone,
                u.ativo AS usuario_ativo,
                u.criado_em AS usuario_criado_em,
                u.atualizado_em AS usuario_atualizado_em

            FROM emprestimos e
            JOIN exemplares ex ON ex.id = e.exemplar_id
            JOIN livros l ON l.id = ex.livro_id
            JOIN usuarios u ON u.id = e.usuario_id
            """;

    @Override
    public Optional<Emprestimo> buscarPorId(Long id) {
        String sql = SELECT_EMPRESTIMO + " WHERE e.id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(extrairEmprestimo(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DAOException("Erro ao buscar empréstimo na base de dados.", e);
        }
    }

    @Override
    public List<Emprestimo> buscarTodos() {
        List<Emprestimo> emprestimos = new ArrayList<>();

        String sql = SELECT_EMPRESTIMO + " ORDER BY e.id";
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                emprestimos.add(extrairEmprestimo(rs));
            }

            return emprestimos;

        } catch (SQLException e) {
            throw new DAOException("Erro ao listar empréstimos no banco de dados.", e);
        }
    }

    @Override
    public boolean atualizar(Emprestimo emprestimo) {
        String sql = """
                UPDATE emprestimos
                SET
                    exemplar_id = ?,
                    usuario_id = ?,
                    data_emprestimo = ?,
                    data_prevista_devolucao = ?,
                    data_devolucao_efetiva = ?,
                    status = ?,
                    multa_paga = ?
                WHERE id = ?
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, emprestimo.getExemplarId());
            ps.setLong(2, emprestimo.getUsuarioId());
            ps.setObject(3, emprestimo.getDataEmprestimo());
            ps.setObject(4, emprestimo.getDataPrevistaDevolucao());

            if (emprestimo.getDataDevolucaoEfetiva() != null) {
                ps.setObject(5, emprestimo.getDataDevolucaoEfetiva());
            } else {
                ps.setNull(5, Types.TIMESTAMP_WITH_TIMEZONE);
            }

            ps.setString(6, emprestimo.getStatus().name());
            ps.setBigDecimal(7, emprestimo.getMultaPaga());
            ps.setLong(8, emprestimo.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DAOException("Erro ao atualizar o empréstimo de ID: " + emprestimo.getId(), e);
        }
    }

    @Override
    public boolean existeEmprestimoEmAbertoPorUsuario(Long usuarioId) {
        String sql = """
                SELECT 1
                FROM emprestimos
                WHERE usuario_id = ? AND status = ?
                LIMIT 1
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, usuarioId);
            ps.setString(2, StatusEmprestimo.ATIVO.name());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DAOException("Erro ao verificar empréstimos em aberto do usuário de ID: " + usuarioId, e);
        }
    }

    @Override
    public boolean existeEmprestimoPorUsuario(Long usuarioId) {
        String sql = """
                SELECT 1
                FROM emprestimos
                WHERE usuario_id = ?
                LIMIT 1
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, usuarioId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DAOException("Erro ao verificar empréstimos do usuário de ID: " + usuarioId, e);
        }
    }

    @Override
    public boolean existeEmprestimoPorExemplar(Long exemplarId) {
        String sql = """
                SELECT 1
                FROM emprestimos
                WHERE exemplar_id = ?
                LIMIT 1
                """;
        try (Connection conn = ConnectionFactory.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, exemplarId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new DAOException("Erro ao verificar empréstimos do exemplar de ID: " + exemplarId, e);
        }
    }

    @Override
    public Emprestimo registrarComExemplarDisponivel(Emprestimo emprestimo) {
        String verificarUsuarioSql = "SELECT ativo FROM usuarios WHERE id = ? FOR UPDATE";
        String verificarEmprestimoSql = """
                SELECT 1 FROM emprestimos
                WHERE usuario_id = ? AND status = ?
                LIMIT 1
                """;
        String verificarEmprestimoExemplarSql = """
                SELECT 1 FROM emprestimos
                WHERE exemplar_id = ? AND status = ?
                LIMIT 1
                """;
        String atualizarExemplarSql = """
                UPDATE exemplares
                SET status = ?
                WHERE id = ? AND status = ?
                """;
        String inserirEmprestimoSql = """
                INSERT INTO emprestimos (
                    exemplar_id, usuario_id, data_emprestimo,
                    data_prevista_devolucao, data_devolucao_efetiva, status, multa_paga
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                RETURNING id, criado_em, atualizado_em
                """;

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                boolean usuarioAtivo;
                try (PreparedStatement ps = conn.prepareStatement(verificarUsuarioSql)) {
                    ps.setLong(1, emprestimo.getUsuarioId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new UsuarioNaoEncontradoException(emprestimo.getUsuarioId());
                        }
                        usuarioAtivo = rs.getBoolean("ativo");
                    }
                }
                if (!usuarioAtivo) {
                    throw new RegraNegocioException("Usuários inativos não podem realizar empréstimos.");
                }

                try (PreparedStatement ps = conn.prepareStatement(verificarEmprestimoSql)) {
                    ps.setLong(1, emprestimo.getUsuarioId());
                    ps.setString(2, StatusEmprestimo.ATIVO.name());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new RegraNegocioException("O usuário já possui um empréstimo em aberto.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(verificarEmprestimoExemplarSql)) {
                    ps.setLong(1, emprestimo.getExemplarId());
                    ps.setString(2, StatusEmprestimo.ATIVO.name());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new RegraNegocioException("Este exemplar já possui empréstimo em aberto.");
                        }
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(atualizarExemplarSql)) {
                    ps.setString(1, StatusExemplar.EMPRESTADO.name());
                    ps.setLong(2, emprestimo.getExemplarId());
                    ps.setString(3, StatusExemplar.DISPONIVEL.name());
                    if (ps.executeUpdate() != 1) {
                        throw new RegraNegocioException("O exemplar não está disponível para empréstimo.");
                    }
                }

                long idGerado;
                OffsetDateTime criadoEm;
                OffsetDateTime atualizadoEm;
                try (PreparedStatement ps = conn.prepareStatement(inserirEmprestimoSql)) {
                    ps.setLong(1, emprestimo.getExemplarId());
                    ps.setLong(2, emprestimo.getUsuarioId());
                    ps.setObject(3, emprestimo.getDataEmprestimo());
                    ps.setObject(4, emprestimo.getDataPrevistaDevolucao());
                    ps.setNull(5, Types.TIMESTAMP_WITH_TIMEZONE);
                    ps.setString(6, emprestimo.getStatus().name());
                    ps.setBigDecimal(7, emprestimo.getMultaPaga());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DAOException("Não foi possível recuperar o empréstimo cadastrado.");
                        }
                        idGerado = rs.getLong("id");
                        criadoEm = rs.getObject("criado_em", OffsetDateTime.class);
                        atualizadoEm = rs.getObject("atualizado_em", OffsetDateTime.class);
                    }
                }

                conn.commit();
                emprestimo.setId(idGerado);
                emprestimo.setCriadoEm(criadoEm);
                emprestimo.setAtualizadoEm(atualizadoEm);
                return emprestimo;
            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                if (e instanceof SQLException sqlException) {
                    throw new DAOException("Erro ao registrar empréstimo.", sqlException);
                }
                throw (RuntimeException) e;
            } finally {
                restaurarAutoCommit(conn);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao registrar empréstimo.", e);
        }
    }

    @Override
    public boolean finalizarComExemplarDisponivel(Emprestimo emprestimo) {
        String atualizarEmprestimoSql = """
                UPDATE emprestimos
                SET data_devolucao_efetiva = ?, status = ?
                WHERE id = ? AND status = ?
                """;
        String atualizarExemplarSql = """
                UPDATE exemplares
                SET status = ?
                WHERE id = ? AND status = ?
                """;

        try (Connection conn = ConnectionFactory.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(atualizarEmprestimoSql)) {
                    if (emprestimo.getDataDevolucaoEfetiva() == null) {
                        ps.setNull(1, Types.TIMESTAMP_WITH_TIMEZONE);
                    } else {
                        ps.setObject(1, emprestimo.getDataDevolucaoEfetiva());
                    }
                    ps.setString(2, emprestimo.getStatus().name());
                    ps.setLong(3, emprestimo.getId());
                    ps.setString(4, StatusEmprestimo.ATIVO.name());
                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(atualizarExemplarSql)) {
                    ps.setString(1, StatusExemplar.DISPONIVEL.name());
                    ps.setLong(2, emprestimo.getExemplarId());
                    ps.setString(3, StatusExemplar.EMPRESTADO.name());
                    if (ps.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException | RuntimeException e) {
                rollback(conn, e);
                if (e instanceof SQLException sqlException) {
                    throw new DAOException("Erro ao finalizar empréstimo.", sqlException);
                }
                throw (RuntimeException) e;
            } finally {
                restaurarAutoCommit(conn);
            }
        } catch (SQLException e) {
            throw new DAOException("Erro ao finalizar empréstimo.", e);
        }
    }

    private void rollback(Connection conn, Throwable original) {
        try {
            conn.rollback();
        } catch (SQLException rollbackException) {
            original.addSuppressed(rollbackException);
        }
    }

    private void restaurarAutoCommit(Connection conn) {
        try {
            if (!conn.getAutoCommit()) {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
            // Conexão será descartada ao fechar.
        }
    }

    private Emprestimo extrairEmprestimo(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario(
                rs.getLong("usuario_id"),
                rs.getString("usuario_nome"),
                rs.getString("usuario_cpf"),
                rs.getString("usuario_email"),
                rs.getString("usuario_telefone"),
                rs.getBoolean("usuario_ativo"),
                rs.getObject("usuario_criado_em", OffsetDateTime.class),
                rs.getObject("usuario_atualizado_em", OffsetDateTime.class));

        Livro livro = new Livro(
                rs.getLong("livro_id"),
                rs.getString("livro_titulo"),
                rs.getString("livro_autor"),
                rs.getString("livro_isbn"),
                rs.getObject("livro_ano_publicacao", Integer.class),
                rs.getString("livro_categoria"),
                rs.getObject("livro_criado_em", OffsetDateTime.class),
                rs.getObject("livro_atualizado_em", OffsetDateTime.class));

        Exemplar exemplar = new Exemplar(
                rs.getLong("exemplar_id"),
                livro,
                rs.getString("codigo_patrimonio"),
                StatusExemplar.valueOf(rs.getString("exemplar_status")),
                rs.getString("observacoes"),
                rs.getObject("exemplar_criado_em", OffsetDateTime.class),
                rs.getObject("exemplar_atualizado_em", OffsetDateTime.class));

        return new Emprestimo(
                rs.getLong("emprestimo_id"),
                exemplar,
                usuario,
                rs.getObject("data_emprestimo", OffsetDateTime.class),
                rs.getObject("data_prevista_devolucao", LocalDate.class),
                rs.getObject("data_devolucao_efetiva", OffsetDateTime.class),
                StatusEmprestimo.valueOf(rs.getString("emprestimo_status")),
                rs.getBigDecimal("multa_paga"),
                rs.getObject("emprestimo_criado_em", OffsetDateTime.class),
                rs.getObject("emprestimo_atualizado_em", OffsetDateTime.class));
    }
}
