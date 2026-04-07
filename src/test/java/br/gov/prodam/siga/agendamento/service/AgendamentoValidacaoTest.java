package br.gov.prodam.siga.agendamento.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.Mockito.mock;

import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoRequest;
import br.gov.prodam.siga.agendamento.exception.ValidacaoException;

class AgendamentoValidacaoTest {

    private AgendamentoService service;

    @BeforeEach
    void setUp() {
        // We only test validation logic; dependencies are mocked and never called
        service = new AgendamentoService(
                mock(br.gov.prodam.siga.agendamento.client.AgendamentoSoapClient.class),
                mock(br.gov.prodam.siga.agendamento.repository.AgendamentoVagaRepository.class),
                mock(br.gov.prodam.siga.agendamento.repository.ConsultaAgendamentoRepository.class)
        );
    }

    @Test
    void deveLancarExcecaoQuandoCmesExecutanteAusente() {
        PesquisarAgendamentoRequest req = buildRequest(null, "980016286972973",
                "01/01/2024", "10/01/2024", null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("cmesExecutante");
    }

    @Test
    void deveLancarExcecaoQuandoCnsProfissionalAusente() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", null,
                "01/01/2024", "10/01/2024", null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("cnsProfissional");
    }

    @Test
    void deveLancarExcecaoQuandoCnsProfissionalComTamanhoInvalido() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "12345",
                "01/01/2024", "10/01/2024", null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("15 dígitos");
    }

    @Test
    void deveLancarExcecaoQuandoNenhumPareDeDatasFornecido() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                null, null, null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("par de datas");
    }

    @Test
    void deveLancarExcecaoQuandoIntervaloMaiorQue15Dias() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                "01/01/2024", "17/01/2024", null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("15 dias");
    }

    @Test
    void deveLancarExcecaoQuandoDataInicialMaiorQueDataFinal() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                "10/01/2024", "05/01/2024", null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class)
                .hasMessageContaining("posterior");
    }

    @ParameterizedTest
    @CsvSource({
        "2024-01-01, dataVagaInicial",
        "01/13/2024, dataVagaInicial",
        "32/01/2024, dataVagaInicial"
    })
    void deveLancarExcecaoQuandoFormatoDataInvalido(String data, String campo) {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                data, "10/01/2024", null, null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class);
    }

    @Test
    void deveAceitarRequestValida() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                "01/01/2024", "15/01/2024", null, null);

        assertThatCode(() -> service.validar(req)).doesNotThrowAnyException();
    }

    @Test
    void deveAceitarRequestComDatasDeAlteracao() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                null, null, "01/01/2024", "10/01/2024");

        assertThatCode(() -> service.validar(req)).doesNotThrowAnyException();
    }

    @Test
    void deveAceitarRequestComAmbosOsPares() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                "01/01/2024", "10/01/2024", "01/01/2024", "10/01/2024");

        assertThatCode(() -> service.validar(req)).doesNotThrowAnyException();
    }

    @Test
    void deveLancarExcecaoQuandoApenasDatasDeAlteracaoInicialFornecidasSemFinal() {
        PesquisarAgendamentoRequest req = buildRequest("2787768", "980016286972973",
                null, null, "01/01/2024", null);

        assertThatThrownBy(() -> service.validar(req))
                .isInstanceOf(ValidacaoException.class);
    }

    private PesquisarAgendamentoRequest buildRequest(
            String cmes, String cns,
            String vagaInicial, String vagaFinal,
            String alteracaoInicial, String alteracaoFinal) {

        PesquisarAgendamentoRequest req = new PesquisarAgendamentoRequest();
        req.setCmesExecutante(cmes);
        req.setCnsProfissional(cns);
        req.setDataVagaInicial(vagaInicial);
        req.setDataVagaFinal(vagaFinal);
        req.setDataAlteracaoInicial(alteracaoInicial);
        req.setDataAlteracaoFinal(alteracaoFinal);
        return req;
    }
}
