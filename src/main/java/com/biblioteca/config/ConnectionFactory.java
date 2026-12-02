package com.biblioteca.config;

import com.biblioteca.exception.DAOException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionFactory {

    private static volatile HikariDataSource dataSource;

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
        dataSource = null;
    }

    private static HikariDataSource getDataSource() {
        HikariDataSource atual = dataSource;
        if (atual != null && !atual.isClosed()) {
            return atual;
        }
        synchronized (ConnectionFactory.class) {
            if (dataSource == null || dataSource.isClosed()) {
                dataSource = criarDataSource();
            }
            return dataSource;
        }
    }

    private static HikariDataSource criarDataSource() {
        Properties props = carregarPropriedades();

        String url = exigirPropriedade(props, "db.url");
        String user = exigirPropriedade(props, "db.user");
        String password = props.getProperty("db.password");
        if (password == null) {
            throw new DAOException("Propriedade 'db.password' não encontrada em db.properties.");
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(password);
        config.setMaximumPoolSize(2);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(30_000);
        config.setIdleTimeout(600_000);
        config.setPoolName("BibliotecaPool");

        try {
            return new HikariDataSource(config);
        } catch (RuntimeException e) {
            throw new DAOException("Erro ao inicializar o pool de conexões com o banco de dados.", e);
        }
    }

    private static Properties carregarPropriedades() {
        Properties props = new Properties();
        try (InputStream input = ConnectionFactory.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new DAOException("Arquivo db.properties não foi encontrado na pasta resources.");
            }
            props.load(input);
            return props;
        } catch (IOException e) {
            throw new DAOException("Erro ao carregar o arquivo db.properties.", e);
        }
    }

    private static String exigirPropriedade(Properties props, String chave) {
        String valor = props.getProperty(chave);
        if (valor == null || valor.isBlank()) {
            throw new DAOException("Propriedade '" + chave + "' ausente ou vazia em db.properties.");
        }
        return valor.strip();
    }
}
