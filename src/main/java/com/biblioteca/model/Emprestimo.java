package com.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Objects;

import com.biblioteca.exception.RegraNegocioException;

public class Emprestimo {
    private Long id;
    private Exemplar exemplar;
    private Usuario usuario;
    private OffsetDateTime dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private OffsetDateTime dataDevolucaoEfetiva;
    private StatusEmprestimo status;
    private BigDecimal multaPaga;
    private OffsetDateTime criadoEm;
    private OffsetDateTime atualizadoEm;

    public Emprestimo(
            Exemplar exemplar,
            Usuario usuario,
            LocalDate dataPrevistaDevolucao) {

        validarExemplar(exemplar);
        validarUsuario(usuario);
        validarDataPrevistaDevolucao(dataPrevistaDevolucao);
        this.exemplar = exemplar;
        this.usuario = usuario;
        this.dataEmprestimo = OffsetDateTime.now();
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;

        this.status = StatusEmprestimo.ATIVO;
        this.multaPaga = BigDecimal.ZERO;
    }

    public Emprestimo(
            Long id,
            Exemplar exemplar,
            Usuario usuario,
            OffsetDateTime dataEmprestimo,
            LocalDate dataPrevistaDevolucao,
            OffsetDateTime dataDevolucaoEfetiva,
            StatusEmprestimo status,
            BigDecimal multaPaga,
            OffsetDateTime criadoEm,
            OffsetDateTime atualizadoEm) {

        this.id = id;
        this.exemplar = exemplar;
        this.usuario = usuario;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
        this.dataDevolucaoEfetiva = dataDevolucaoEfetiva;
        this.status = status;
        this.multaPaga = multaPaga;
        this.criadoEm = criadoEm;
        this.atualizadoEm = atualizadoEm;
    }

    public void registrarDevolucao(OffsetDateTime dataDevolucao) {
        exigirAtivo("devolver");
        validarDataDevolucaoEfetiva(dataEmprestimo, dataDevolucao);
        this.dataDevolucaoEfetiva = dataDevolucao;
        this.status = StatusEmprestimo.DEVOLVIDO;
    }

    public void cancelar() {
        exigirAtivo("cancelar");
        this.status = StatusEmprestimo.CANCELADO;
    }

    public boolean isAtrasado() {
        return isAtrasado(LocalDate.now());
    }

    public boolean isAtrasado(LocalDate dataReferencia) {
        Objects.requireNonNull(dataReferencia, "Data de referência não pode ser nula.");
        return status == StatusEmprestimo.ATIVO
                && dataPrevistaDevolucao != null
                && dataReferencia.isAfter(dataPrevistaDevolucao);
    }

    private void exigirAtivo(String acao) {
        if (status != StatusEmprestimo.ATIVO) {
            throw new RegraNegocioException("Só é possível " + acao + " empréstimos ativos.");
        }
    }

    public void pagarMulta(BigDecimal valor) {
        validarMultaPaga(valor);
        this.multaPaga = this.multaPaga.add(valor);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        validarId(id);
        this.id = id;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public void setExemplar(Exemplar exemplar) {
        validarExemplar(exemplar);
        this.exemplar = exemplar;
    }

    public Long getExemplarId() {
        return (this.exemplar != null) ? this.exemplar.getId() : null;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        validarUsuario(usuario);
        this.usuario = usuario;
    }

    public Long getUsuarioId() {
        return (this.usuario != null) ? this.usuario.getId() : null;
    }

    public OffsetDateTime getDataEmprestimo() {
        return dataEmprestimo;
    }

    public void setDataEmprestimo(OffsetDateTime dataEmprestimo) {
        validarDataEmprestimo(dataEmprestimo);
        if (dataDevolucaoEfetiva != null) {
            validarDataDevolucaoEfetiva(dataEmprestimo, dataDevolucaoEfetiva);
        }
        this.dataEmprestimo = dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public void setDataPrevistaDevolucao(LocalDate dataPrevistaDevolucao) {
        validarDataPrevistaDevolucao(dataPrevistaDevolucao);
        this.dataPrevistaDevolucao = dataPrevistaDevolucao;
    }

    public OffsetDateTime getDataDevolucaoEfetiva() {
        return dataDevolucaoEfetiva;
    }

    public void setDataDevolucaoEfetiva(OffsetDateTime dataDevolucaoEfetiva) {
        if (dataDevolucaoEfetiva != null) {
            if (status == StatusEmprestimo.ATIVO) {
                throw new IllegalStateException(
                        "Use registrarDevolucao(OffsetDateTime) para registrar a devolução.");
            }
            validarDataDevolucaoEfetiva(dataEmprestimo, dataDevolucaoEfetiva);
        } else if (status == StatusEmprestimo.DEVOLVIDO) {
            throw new IllegalArgumentException(
                    "Empréstimo devolvido deve possuir data de devolução efetiva.");
        }
        this.dataDevolucaoEfetiva = dataDevolucaoEfetiva;
    }

    public StatusEmprestimo getStatus() {
        return status;
    }

    public void setStatus(StatusEmprestimo status) {
        validarStatus(status);
        if (status == StatusEmprestimo.DEVOLVIDO) {
            throw new IllegalStateException(
                    "Use registrarDevolucao(OffsetDateTime) para marcar como devolvido.");
        }
        if (this.status == StatusEmprestimo.DEVOLVIDO) {
            throw new IllegalStateException(
                    "Não é possível alterar o status de um empréstimo já devolvido.");
        }
        this.status = status;
    }

    public BigDecimal getMultaPaga() {
        return multaPaga;
    }

    public void setMultaPaga(BigDecimal multaPaga) {
        validarMultaPaga(multaPaga);
        this.multaPaga = multaPaga;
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
            throw new IllegalArgumentException("ID do empréstimo deve ser maior que zero.");
        }
    }

    private void validarExemplar(Exemplar exemplar) {
        if (exemplar == null) {
            throw new IllegalArgumentException("Exemplar não pode ser nulo.");
        }
        if (exemplar.getId() == null || exemplar.getId() <= 0) {
            throw new IllegalArgumentException("Exemplar deve possuir um ID válido.");
        }
    }

    private void validarDataEmprestimo(OffsetDateTime dataEmprestimo) {
        if (dataEmprestimo == null) {
            throw new IllegalArgumentException("Data do empréstimo não pode ser nula.");
        }
    }

    private void validarDataDevolucaoEfetiva(
            OffsetDateTime dataEmprestimo,
            OffsetDateTime dataDevolucaoEfetiva) {

        if (dataDevolucaoEfetiva == null) {
            throw new IllegalArgumentException("Data de devolução efetiva não pode ser nula.");
        }
        validarDataEmprestimo(dataEmprestimo);
        if (dataDevolucaoEfetiva.isBefore(dataEmprestimo)) {
            throw new IllegalArgumentException(
                    "Data de devolução não pode ser anterior à data do empréstimo.");
        }
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario não pode ser nulo.");
        }
        if (usuario.getId() == null || usuario.getId() <= 0) {
            throw new IllegalArgumentException("Usuário deve possuir um ID válido.");
        }
    }

    private void validarDataPrevistaDevolucao(LocalDate dataPrevistaDevolucao) {
        if (dataPrevistaDevolucao == null) {
            throw new IllegalArgumentException("Data prevista de devolução não pode ser nula.");
        }
    }

    private void validarStatus(StatusEmprestimo status) {
        if (status == null) {
            throw new IllegalArgumentException("Status do empréstimo não pode ser nulo.");
        }
    }

    private void validarMultaPaga(BigDecimal multaPaga) {
        if (multaPaga == null) {
            throw new IllegalArgumentException("Multa paga não pode ser nula.");
        }

        if (multaPaga.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Multa paga não pode ser negativa.");
        }

        if (multaPaga.scale() > 2) {
            throw new IllegalArgumentException(
                    "Multa paga não pode ter mais de 2 casas decimais.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof Emprestimo that))
            return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Emprestimo{" +
                "id=" + id +
                ", exemplarId=" + getExemplarId() +
                ", usuarioId=" + getUsuarioId() +
                ", status=" + status +
                ", dataPrevistaDevolucao=" + dataPrevistaDevolucao +
                ", multaPaga=" + multaPaga +
                '}';
    }
}
