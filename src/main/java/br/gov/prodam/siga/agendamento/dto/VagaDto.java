package br.gov.prodam.siga.agendamento.dto;

public class VagaDto {

    private String codAgendamento;
    private String cnsPaciente;
    private String codEspecialidade;
    private String codMotivoCancelamento;
    private String codProcedimento;
    private String dataHoraCancelamento;
    private String dataHoraVaga;
    private String dataUltimaAlteracao;
    private String descricaoProcedimento;
    private String especialidade;
    private String flagOcupada;
    private String tipoAgenda;
    private String tipoConsulta;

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

    public String getDataHoraCancelamento() {
        return dataHoraCancelamento;
    }

    public void setDataHoraCancelamento(String dataHoraCancelamento) {
        this.dataHoraCancelamento = dataHoraCancelamento;
    }

    public String getDataHoraVaga() {
        return dataHoraVaga;
    }

    public void setDataHoraVaga(String dataHoraVaga) {
        this.dataHoraVaga = dataHoraVaga;
    }

    public String getDataUltimaAlteracao() {
        return dataUltimaAlteracao;
    }

    public void setDataUltimaAlteracao(String dataUltimaAlteracao) {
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
}
