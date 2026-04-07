package br.gov.prodam.siga.agendamento.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.prodam.siga.agendamento.domain.ConsultaAgendamento;

public interface ConsultaAgendamentoRepository extends JpaRepository<ConsultaAgendamento, Long> {
}
