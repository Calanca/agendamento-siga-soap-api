package br.gov.prodam.siga.agendamento.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "consulta_agendamento")
public class ConsultaAgendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cmes_executante", nullable = false, length = 20)
    private String cmesExecutante;

    @Column(name = "cns_profissional", nullable = false, length = 15)
    private String cnsProfissional;

    @Column(name = "data_vaga_inicial", length = 10)
    private String dataVagaInicial;

    @Column(name = "data_vaga_final", length = 10)
    private String dataVagaFinal;

    @Column(name = "data_alteracao_inicial", length = 10)
    private String dataAlteracaoInicial;

    @Column(name = "data_alteracao_final", length = 10)
    private String dataAlteracaoFinal;

    @Column(name = "dt_consulta", nullable = false)
    private LocalDateTime dtConsulta;

    @Column(name = "status_retorno", length = 10)
    private String statusRetorno;

    @Column(name = "total_vagas")
    private Integer totalVagas;

    @Column(name = "descricao_retorno", length = 2000)
    private String descricaoRetorno;

    @PrePersist
    void prePersist() {
        dtConsulta = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCmesExecutante() {
        return cmesExecutante;
    }

    public void setCmesExecutante(String cmesExecutante) {
        this.cmesExecutante = cmesExecutante;
    }

    public String getCnsProfissional() {
        return cnsProfissional;
    }

    public void setCnsProfissional(String cnsProfissional) {
        this.cnsProfissional = cnsProfissional;
    }

    public String getDataVagaInicial() {
        return dataVagaInicial;
    }

    public void setDataVagaInicial(String dataVagaInicial) {
        this.dataVagaInicial = dataVagaInicial;
    }

    public String getDataVagaFinal() {
        return dataVagaFinal;
    }

    public void setDataVagaFinal(String dataVagaFinal) {
        this.dataVagaFinal = dataVagaFinal;
    }

    public String getDataAlteracaoInicial() {
        return dataAlteracaoInicial;
    }

    public void setDataAlteracaoInicial(String dataAlteracaoInicial) {
        this.dataAlteracaoInicial = dataAlteracaoInicial;
    }

    public String getDataAlteracaoFinal() {
        return dataAlteracaoFinal;
    }

    public void setDataAlteracaoFinal(String dataAlteracaoFinal) {
        this.dataAlteracaoFinal = dataAlteracaoFinal;
    }

    public LocalDateTime getDtConsulta() {
        return dtConsulta;
    }

    public void setDtConsulta(LocalDateTime dtConsulta) {
        this.dtConsulta = dtConsulta;
    }

    public String getStatusRetorno() {
        return statusRetorno;
    }

    public void setStatusRetorno(String statusRetorno) {
        this.statusRetorno = statusRetorno;
    }

    public Integer getTotalVagas() {
        return totalVagas;
    }

    public void setTotalVagas(Integer totalVagas) {
        this.totalVagas = totalVagas;
    }

    public String getDescricaoRetorno() {
        return descricaoRetorno;
    }

    public void setDescricaoRetorno(String descricaoRetorno) {
        this.descricaoRetorno = descricaoRetorno;
    }
}
