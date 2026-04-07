package br.gov.prodam.siga.agendamento.dto;

import java.util.List;

public class PesquisarAgendamentoResponse {

    private String status;
    private String descricao;
    private int totalVagas;
    private List<VagaDto> vagas;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getTotalVagas() {
        return totalVagas;
    }

    public void setTotalVagas(int totalVagas) {
        this.totalVagas = totalVagas;
    }

    public List<VagaDto> getVagas() {
        return vagas;
    }

    public void setVagas(List<VagaDto> vagas) {
        this.vagas = vagas;
    }
}
