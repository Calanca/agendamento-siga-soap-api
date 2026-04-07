package br.gov.prodam.siga.agendamento.dto;

/**
 * Request DTO for the pesquisarAgendamento operation.
 * Dates must be in DD/MM/AAAA format.
 * Either (dataVagaInicial + dataVagaFinal) or (dataAlteracaoInicial + dataAlteracaoFinal) must be provided.
 */
public class PesquisarAgendamentoRequest {

    private String cmesExecutante;
    private String cnsProfissional;

    private String dataVagaInicial;
    private String dataVagaFinal;
    private String dataAlteracaoInicial;
    private String dataAlteracaoFinal;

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
}
