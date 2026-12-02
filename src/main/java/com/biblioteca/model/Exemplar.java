package com.biblioteca.model;

import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Objects;

public class Exemplar {

    private static final int CODIGO_PATRIMONIO_MAX_LENGTH = 50;
    private static final int OBSERVACOES_MAX_LENGTH = 255;

    private Long id;
    private Livro livro;
    private String codigoPatrimonio;
    private StatusExemplar status;
    private String observacoes;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    public Exemplar(Livro livro,
                    String codigoPatrimonio,
                    String observacoes) {

        validarLivro(livro);
        this.livro = livro;
        this.codigoPatrimonio = validarENormalizarCodigoPatrimonio(codigoPatrimonio);
        this.status = StatusExemplar.DISPONIVEL;
        this.observacoes = validarENormalizarObservacoes(observacoes);
    }

    public Exemplar(
            Long id,
            Livro livro,
            String codigoPatrimonio,
            StatusExemplar status,
            String observacoes,
            OffsetDateTime criadoEm,
            OffsetDateTime atualizadoEm) {

        this.id = id;
        this.livro = livro;
        this.codigoPatrimonio = codigoPatrimonio;
        this.status = status;
        this.observacoes = observacoes;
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

    public Livro getLivro() {
        return livro;
    }

    public void setLivro(Livro livro) {
        validarLivro(livro);
        this.livro = livro;
    }

    public Long getLivroId() {
        return (this.livro != null) ? this.livro.getId() : null;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public void setCodigoPatrimonio(String codigoPatrimonio) {
        this.codigoPatrimonio = validarENormalizarCodigoPatrimonio(codigoPatrimonio);
    }

    public StatusExemplar getStatus() {
        return status;
    }

    public void setStatus(StatusExemplar status) {
        validarStatus(status);
        this.status = status;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = validarENormalizarObservacoes(observacoes);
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
            throw new IllegalArgumentException(
                    "ID do exemplar deve ser maior que zero."
            );
        }
    }

    private void validarLivro(Livro livro) {
        if (livro == null) {
            throw new IllegalArgumentException("Livro não pode ser nulo.");
        }
    }

    private void validarStatus(StatusExemplar status) {
        if (status == null) {
            throw new IllegalArgumentException("Status do exemplar não pode ser nulo.");
        }
    }

    public static String normalizarCodigoPatrimonio(String codigoPatrimonio) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank()) {
            throw new IllegalArgumentException(
                    "Código de patrimônio não pode ser nulo ou vazio."
            );
        }

        String codigoNormalizado =
                codigoPatrimonio.strip().toUpperCase(Locale.ROOT);

        if (codigoNormalizado.length() > CODIGO_PATRIMONIO_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Código de patrimônio excede o tamanho máximo de "
                            + CODIGO_PATRIMONIO_MAX_LENGTH + " caracteres."
            );
        }

        return codigoNormalizado;
    }

    private String validarENormalizarCodigoPatrimonio(String codigoPatrimonio) {
        return normalizarCodigoPatrimonio(codigoPatrimonio);
    }

    private String validarENormalizarObservacoes(String observacoes) {
        if (observacoes == null || observacoes.isBlank()) {
            return null;
        }

        String observacoesNormalizadas = observacoes.strip();

        if (observacoesNormalizadas.length() > OBSERVACOES_MAX_LENGTH) {
            throw new IllegalArgumentException(
                    "Observações excedem o tamanho máximo de "
                            + OBSERVACOES_MAX_LENGTH + " caracteres."
            );
        }

        return observacoesNormalizadas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Exemplar exemplar))
            return false;
        return codigoPatrimonio != null && codigoPatrimonio.equals(exemplar.codigoPatrimonio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigoPatrimonio);
    }

    @Override
    public String toString() {
        return "Exemplar{" +
                "id=" + id +
                ", livro=" + (livro != null ? livro.getTitulo() : "null") +
                ", codigoPatrimonio='" + codigoPatrimonio + '\'' +
                ", status=" + status +
                ", observacoes='" + observacoes + '\'' +
                ", criadoEm=" + criadoEm +
                ", atualizadoEm=" + atualizadoEm +
                '}';
    }
}
