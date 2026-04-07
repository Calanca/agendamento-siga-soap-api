package br.gov.prodam.siga.agendamento.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "agendamento_vaga")
public class AgendamentoVaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cod_agendamento", nullable = false, unique = true, length = 50)
    private String codAgendamento;

    @Column(name = "cns_paciente", length = 15)
    private String cnsPaciente;

    @Column(name = "cod_especialidade", length = 50)
    private String codEspecialidade;

    @Column(name = "cod_motivo_cancelamento", length = 50)
    private String codMotivoCancelamento;

    @Column(name = "cod_procedimento", length = 20)
    private String codProcedimento;

    @Column(name = "data_hora_cancelamento")
    private LocalDateTime dataHoraCancelamento;

    @Column(name = "data_hora_vaga")
    private LocalDateTime dataHoraVaga;

    @Column(name = "data_ultima_alteracao")
    private LocalDateTime dataUltimaAlteracao;

    @Column(name = "descricao_procedimento", length = 500)
    private String descricaoProcedimento;

    @Column(name = "especialidade", length = 255)
    private String especialidade;

    @Column(name = "flag_ocupada", length = 1)
    private String flagOcupada;

    @Column(name = "tipo_agenda", length = 1)
    private String tipoAgenda;

    @Column(name = "tipo_consulta", length = 1)
    private String tipoConsulta;

    @Column(name = "dt_criacao", nullable = false, updatable = false)
    private LocalDateTime dtCriacao;

    @Column(name = "dt_atualizacao", nullable = false)
    private LocalDateTime dtAtualizacao;

    @PrePersist
    void prePersist() {
        dtCriacao = LocalDateTime.now();
        dtAtualizacao = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        dtAtualizacao = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodAgendamento() {
        return codAgendamento;
    }

    public void setCodAgendamento(String codAgendamento) {
        this.codAgendamento = codAgendamento;
    }

    public String getCnsPaciente() {
        return cnsPaciente;
    }

    public void setCnsPaciente(String cnsPaciente) {
        this.cnsPaciente = cnsPaciente;
    }

    public String getCodEspecialidade() {
        return codEspecialidade;
    }

    public void setCodEspecialidade(String codEspecialidade) {
        this.codEspecialidade = codEspecialidade;
    }

    public String getCodMotivoCancelamento() {
        return codMotivoCancelamento;
    }

    public void setCodMotivoCancelamento(String codMotivoCancelamento) {
        this.codMotivoCancelamento = codMotivoCancelamento;
    }

    public String getCodProcedimento() {
        return codProcedimento;
    }

    public void setCodProcedimento(String codProcedimento) {
        this.codProcedimento = codProcedimento;
    }

    public LocalDateTime getDataHoraCancelamento() {
        return dataHoraCancelamento;
    }

    public void setDataHoraCancelamento(LocalDateTime dataHoraCancelamento) {
        this.dataHoraCancelamento = dataHoraCancelamento;
    }

    public LocalDateTime getDataHoraVaga() {
        return dataHoraVaga;
    }

    public void setDataHoraVaga(LocalDateTime dataHoraVaga) {
        this.dataHoraVaga = dataHoraVaga;
    }

    public LocalDateTime getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    public void setDataUltimaAlteracao(LocalDateTime dataUltimaAlteracao) {
        this.dataUltimaAlteracao = dataUltimaAlteracao;
    }

    public String getDescricaoProcedimento() {
        return descricaoProcedimento;
    }

    public void setDescricaoProcedimento(String descricaoProcedimento) {
        this.descricaoProcedimento = descricaoProcedimento;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }

    public String getFlagOcupada() {
        return flagOcupada;
    }

    public void setFlagOcupada(String flagOcupada) {
        this.flagOcupada = flagOcupada;
    }

    public String getTipoAgenda() {
        return tipoAgenda;
    }

    public void setTipoAgenda(String tipoAgenda) {
        this.tipoAgenda = tipoAgenda;
    }

    public String getTipoConsulta() {
        return tipoConsulta;
    }

    public void setTipoConsulta(String tipoConsulta) {
        this.tipoConsulta = tipoConsulta;
    }

    public LocalDateTime getDtCriacao() {
        return dtCriacao;
    }

    public void setDtCriacao(LocalDateTime dtCriacao) {
        this.dtCriacao = dtCriacao;
    }

    public LocalDateTime getDtAtualizacao() {
        return dtAtualizacao;
    }

    public void setDtAtualizacao(LocalDateTime dtAtualizacao) {
        this.dtAtualizacao = dtAtualizacao;
    }
}
