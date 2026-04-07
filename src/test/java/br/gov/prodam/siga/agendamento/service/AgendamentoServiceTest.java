package br.gov.prodam.siga.agendamento.service;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.nullable;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import br.gov.prodam.siga.agendamento.client.AgendamentoSoapClient;
import br.gov.prodam.siga.agendamento.domain.AgendamentoVaga;
import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoRequest;
import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoResponse;
import br.gov.prodam.siga.agendamento.repository.AgendamentoVagaRepository;
import br.gov.prodam.siga.agendamento.repository.ConsultaAgendamentoRepository;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoSoapClient soapClient;

    @Mock
    private AgendamentoVagaRepository vagaRepository;

    @Mock
    private ConsultaAgendamentoRepository consultaRepository;

    private AgendamentoService service;

    private static final String SOAP_RESPONSE_XML =
            "<soapenv:Envelope xmlns:soapenv=\"http://www.w3.org/2003/05/soap-envelope\">" +
            "<soapenv:Body>" +
            "<ns:pesquisarAgendamentoResponse xmlns:ns=\"http://service.agendamento.prodam.sp.gov.br\">" +
            "<ns:return xmlns:ax25=\"http://domain.agendamento.prodam.sp.gov.br/xsd\">" +
            "<ax25:status>OK</ax25:status>" +
            "<ax25:descricao>Pesquisa realizada com sucesso!</ax25:descricao>" +
            "<ax25:totalVagas>1</ax25:totalVagas>" +
            "<ax25:vagas>" +
            "<ax25:vaga>" +
            "<ax25:codAgendamento>774071200</ax25:codAgendamento>" +
            "<ax25:cnsPaciente>706004875774749</ax25:cnsPaciente>" +
            "<ax25:codEspecialidade>59</ax25:codEspecialidade>" +
            "<ax25:codProcedimento>0301010064</ax25:codProcedimento>" +
            "<ax25:dataHoraVaga>01/01/2024 10:00:00</ax25:dataHoraVaga>" +
            "<ax25:dataUltimaAlteracao>01/01/2024 14:00:00</ax25:dataUltimaAlteracao>" +
            "<ax25:descricaoProcedimento>CONSULTA MEDICA</ax25:descricaoProcedimento>" +
            "<ax25:especialidade>CLINICO GERAL</ax25:especialidade>" +
            "<ax25:flagOcupada>S</ax25:flagOcupada>" +
            "<ax25:tipoAgenda>L</ax25:tipoAgenda>" +
            "<ax25:tipoConsulta>P</ax25:tipoConsulta>" +
            "</ax25:vaga>" +
            "</ax25:vagas>" +
            "</ns:return>" +
            "</ns:pesquisarAgendamentoResponse>" +
            "</soapenv:Body>" +
            "</soapenv:Envelope>";

    @BeforeEach
    void setUp() {
        service = new AgendamentoService(soapClient, vagaRepository, consultaRepository);
    }

    @Test
    void deveInserirVagaQuandoNaoExiste() {
        when(soapClient.pesquisarAgendamento(
            nullable(String.class), nullable(String.class), nullable(String.class),
            nullable(String.class), nullable(String.class), nullable(String.class)))
                .thenReturn(SOAP_RESPONSE_XML);
        when(vagaRepository.findByCodAgendamento("774071200")).thenReturn(Optional.empty());
        when(vagaRepository.save(any(AgendamentoVaga.class))).thenAnswer(inv -> inv.getArgument(0));
        when(consultaRepository.save(any(br.gov.prodam.siga.agendamento.domain.ConsultaAgendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        PesquisarAgendamentoRequest req = buildRequest();
        PesquisarAgendamentoResponse response = service.pesquisar(req);

        assertThat(response.getStatus()).isEqualTo("OK");
        assertThat(response.getTotalVagas()).isEqualTo(1);
        assertThat(response.getVagas()).hasSize(1);
        assertThat(response.getVagas().get(0).getCodAgendamento()).isEqualTo("774071200");

        ArgumentCaptor<AgendamentoVaga> vagaCaptor = ArgumentCaptor.forClass(AgendamentoVaga.class);
        verify(vagaRepository).save(vagaCaptor.capture());
        AgendamentoVaga saved = vagaCaptor.getValue();
        assertThat(saved.getCodAgendamento()).isEqualTo("774071200");
        assertThat(saved.getCnsPaciente()).isEqualTo("706004875774749");
        assertThat(saved.getFlagOcupada()).isEqualTo("S");
    }

    @Test
    void deveAtualizarVagaQuandoJaExiste() {
        AgendamentoVaga existente = new AgendamentoVaga();
        existente.setCodAgendamento("774071200");
        existente.setCnsPaciente("000000000000000");

        when(soapClient.pesquisarAgendamento(
            nullable(String.class), nullable(String.class), nullable(String.class),
            nullable(String.class), nullable(String.class), nullable(String.class)))
                .thenReturn(SOAP_RESPONSE_XML);
        when(vagaRepository.findByCodAgendamento("774071200")).thenReturn(Optional.of(existente));
        when(vagaRepository.save(any(AgendamentoVaga.class))).thenAnswer(inv -> inv.getArgument(0));
        when(consultaRepository.save(any(br.gov.prodam.siga.agendamento.domain.ConsultaAgendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        service.pesquisar(buildRequest());

        ArgumentCaptor<AgendamentoVaga> captor = ArgumentCaptor.forClass(AgendamentoVaga.class);
        verify(vagaRepository).save(captor.capture());
        // Should be the same entity (upsert) with updated cnsPaciente
        assertThat(captor.getValue().getCnsPaciente()).isEqualTo("706004875774749");
    }

    @Test
    void deveRegistrarAuditoriaAposConsulta() {
        when(soapClient.pesquisarAgendamento(
            nullable(String.class), nullable(String.class), nullable(String.class),
            nullable(String.class), nullable(String.class), nullable(String.class)))
                .thenReturn(SOAP_RESPONSE_XML);
        when(vagaRepository.findByCodAgendamento(any())).thenReturn(Optional.empty());
        when(vagaRepository.save(any(AgendamentoVaga.class))).thenAnswer(inv -> inv.getArgument(0));
        when(consultaRepository.save(any(br.gov.prodam.siga.agendamento.domain.ConsultaAgendamento.class))).thenAnswer(inv -> inv.getArgument(0));

        service.pesquisar(buildRequest());

        verify(consultaRepository).save(any(br.gov.prodam.siga.agendamento.domain.ConsultaAgendamento.class));
    }

    private PesquisarAgendamentoRequest buildRequest() {
        PesquisarAgendamentoRequest req = new PesquisarAgendamentoRequest();
        req.setCmesExecutante("2787768");
        req.setCnsProfissional("980016286972973");
        req.setDataVagaInicial("01/01/2024");
        req.setDataVagaFinal("10/01/2024");
        return req;
    }
}
