package br.gov.prodam.siga.agendamento.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.gov.prodam.siga.agendamento.domain.AgendamentoVaga;

public interface AgendamentoVagaRepository extends JpaRepository<AgendamentoVaga, Long> {

    Optional<AgendamentoVaga> findByCodAgendamento(String codAgendamento);
}
