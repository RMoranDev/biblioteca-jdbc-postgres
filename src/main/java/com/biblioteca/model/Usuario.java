package com.biblioteca.model;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

import com.biblioteca.util.CpfValidator;

public class Usuario {
    private static final int NOME_MAX_LENGTH = 150;
    private static final int EMAIL_MAX_LENGTH = 150;
    private static final int TELEFONE_MAX_LENGTH = 20;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Long id;
    private String nome;
    private String cpf;
    private String email;
    private String telefone;
    private boolean ativo;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    public Usuario(String nome, String cpf, String email, String telefone) {
        this.nome = validarENormalizarNome(nome);
        this.cpf = validarENormalizarCpf(cpf);
        this.email = validarENormalizarEmail(email);
        this.telefone = validarENormalizarTelefone(telefone);
        this.ativo = true;
    }

    public Usuario(
            Long id,
            String nome,
            String cpf,
            String email,
            String telefone,
            boolean ativo,
            OffsetDateTime criadoEm,
            OffsetDateTime atualizadoEm) {

        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.telefone = telefone;
        this.ativo = ativo;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        validarId(id);
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = validarENormalizarNome(nome);
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = validarENormalizarCpf(cpf);
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = validarENormalizarEmail(email);
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = validarENormalizarTelefone(telefone);
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(OffsetDateTime criadoEm) {
        this.criadoEm = criadoEm;
    }

    public OffsetDateTime getAtualizadoEm() {
        return atualizadoEm;
    }

    public void setAtualizadoEm(OffsetDateTime atualizadoEm) {
        this.atualizadoEm = atualizadoEm;
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID do usuário deve ser maior que zero.");
        }
    }

    private String validarENormalizarNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome não pode ser nulo ou vazio.");
        }

        nome = nome.strip();

        if (nome.length() > NOME_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Nome excede o tamanho máximo de " + NOME_MAX_LENGTH + " caracteres.");
        }

        return nome;
    }

    private String validarENormalizarCpf(String cpf) {
        if (!CpfValidator.isValid(cpf)) {
            throw new IllegalArgumentException("CPF inválido: " + cpf);
        }

        return CpfValidator.apenasDigitos(cpf);
    }

    public static String normalizarEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("E-mail não pode ser nulo ou vazio.");
        }

        String emailNormalizado = email.strip().toLowerCase(Locale.ROOT);

        if (emailNormalizado.length() > EMAIL_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "E-mail excede o tamanho máximo de " + EMAIL_MAX_LENGTH + " caracteres.");
        }

        if (!EMAIL_PATTERN.matcher(emailNormalizado).matches()) {
            throw new IllegalArgumentException("Formato de e-mail inválido.");
        }

        return emailNormalizado;
    }

    private String validarENormalizarEmail(String email) {
        return normalizarEmail(email);
    }

    private String validarENormalizarTelefone(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            return null;
        }

        telefone = telefone.strip();

        if (telefone.length() > TELEFONE_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Telefone excede o tamanho máximo de " + TELEFONE_MAX_LENGTH + " caracteres.");
        }

        return telefone;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Usuario usuario))
            return false;
        return cpf != null && cpf.equals(usuario.cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cpf);
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", cpf='" + CpfValidator.mascarar(cpf) + '\'' +
                ", email='" + email + '\'' +
                ", telefone='" + telefone + '\'' +
                ", ativo=" + ativo +
                ", criadoEm=" + criadoEm +
                ", atualizadoEm=" + atualizadoEm +
                '}';
    }
}
