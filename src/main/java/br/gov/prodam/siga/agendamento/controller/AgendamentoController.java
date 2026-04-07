package br.gov.prodam.siga.agendamento.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.gov.prodam.siga.agendamento.domain.AgendamentoVaga;
import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoRequest;
import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoResponse;
import br.gov.prodam.siga.agendamento.repository.AgendamentoVagaRepository;
import br.gov.prodam.siga.agendamento.service.AgendamentoService;

@RestController
@RequestMapping("/api/agendamentos")
public class AgendamentoController {

    private final AgendamentoService agendamentoService;
    private final AgendamentoVagaRepository vagaRepository;

    public AgendamentoController(AgendamentoService agendamentoService,
                                 AgendamentoVagaRepository vagaRepository) {
        this.agendamentoService = agendamentoService;
        this.vagaRepository = vagaRepository;
    }

    /**
     * Calls the SIGA Saúde SOAP service, persists the returned appointments and returns the result.
     */
    @PostMapping("/consultar")
    public ResponseEntity<PesquisarAgendamentoResponse> consultar(
            @RequestBody PesquisarAgendamentoRequest request) {

        PesquisarAgendamentoResponse response = agendamentoService.pesquisar(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Lists all persisted appointments.
     */
    @GetMapping
    public ResponseEntity<List<AgendamentoVaga>> listar() {
        return ResponseEntity.ok(vagaRepository.findAll());
    }

    /**
     * Retrieves a single persisted appointment by its SIGA code.
     */
    @GetMapping("/{codAgendamento}")
    public ResponseEntity<AgendamentoVaga> buscarPorCodigo(@PathVariable String codAgendamento) {
        return vagaRepository.findByCodAgendamento(codAgendamento)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
