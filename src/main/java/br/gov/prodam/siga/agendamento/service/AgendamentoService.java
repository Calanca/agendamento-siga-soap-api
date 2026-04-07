package br.gov.prodam.siga.agendamento.service;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import br.gov.prodam.siga.agendamento.client.AgendamentoSoapClient;
import br.gov.prodam.siga.agendamento.domain.AgendamentoVaga;
import br.gov.prodam.siga.agendamento.domain.ConsultaAgendamento;
import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoRequest;
import br.gov.prodam.siga.agendamento.dto.PesquisarAgendamentoResponse;
import br.gov.prodam.siga.agendamento.dto.VagaDto;
import br.gov.prodam.siga.agendamento.exception.SoapIntegracaoException;
import br.gov.prodam.siga.agendamento.exception.ValidacaoException;
import br.gov.prodam.siga.agendamento.repository.AgendamentoVagaRepository;
import br.gov.prodam.siga.agendamento.repository.ConsultaAgendamentoRepository;

@Service
public class AgendamentoService {

    private static final Logger log = LoggerFactory.getLogger(AgendamentoService.class);

    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{2}/\\d{2}/\\d{4}$");
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final int MAX_INTERVAL_DAYS = 15;

    private final AgendamentoSoapClient soapClient;
    private final AgendamentoVagaRepository vagaRepository;
    private final ConsultaAgendamentoRepository consultaRepository;

    public AgendamentoService(AgendamentoSoapClient soapClient,
                              AgendamentoVagaRepository vagaRepository,
                              ConsultaAgendamentoRepository consultaRepository) {
        this.soapClient = soapClient;
        this.vagaRepository = vagaRepository;
        this.consultaRepository = consultaRepository;
    }

    @Transactional
    public PesquisarAgendamentoResponse pesquisar(PesquisarAgendamentoRequest request) {
        validar(request);

        String rawXml;
        try {
            Object result = soapClient.pesquisarAgendamento(
                    request.getCmesExecutante(),
                    request.getCnsProfissional(),
                    request.getDataVagaInicial(),
                    request.getDataVagaFinal(),
                    request.getDataAlteracaoInicial(),
                    request.getDataAlteracaoFinal());
            rawXml = result != null ? result.toString() : "";
        } catch (Exception e) {
            log.error("Falha ao chamar AgendamentoService SOAP: {}", e.getMessage(), e);
            registrarAuditoria(request, "ERRO", 0, e.getMessage());
            throw new SoapIntegracaoException("Falha na comunicação com o serviço SIGA Saúde", e);
        }

        PesquisarAgendamentoResponse response = parseResponse(rawXml);
        persistirVagas(response.getVagas());
        registrarAuditoria(request, response.getStatus(), response.getTotalVagas(), response.getDescricao());

        return response;
    }

    // --- Validation ---

    public void validar(PesquisarAgendamentoRequest request) {
        if (isBlank(request.getCmesExecutante())) {
            throw new ValidacaoException("cmesExecutante é obrigatório.");
        }
        if (isBlank(request.getCnsProfissional())) {
            throw new ValidacaoException("cnsProfissional é obrigatório.");
        }
        if (request.getCnsProfissional().length() != 15) {
            throw new ValidacaoException("cnsProfissional deve ter 15 dígitos.");
        }

        boolean hasVagaDates = hasValue(request.getDataVagaInicial()) || hasValue(request.getDataVagaFinal());
        boolean hasAlteracaoDates = hasValue(request.getDataAlteracaoInicial()) || hasValue(request.getDataAlteracaoFinal());

        if (!hasVagaDates && !hasAlteracaoDates) {
            throw new ValidacaoException(
                    "Informe ao menos um par de datas: (dataVagaInicial + dataVagaFinal) " +
                    "ou (dataAlteracaoInicial + dataAlteracaoFinal).");
        }

        if (hasValue(request.getDataVagaInicial()) || hasValue(request.getDataVagaFinal())) {
            validarPar("dataVagaInicial", request.getDataVagaInicial(),
                       "dataVagaFinal", request.getDataVagaFinal());
        }

        if (hasValue(request.getDataAlteracaoInicial()) || hasValue(request.getDataAlteracaoFinal())) {
            validarPar("dataAlteracaoInicial", request.getDataAlteracaoInicial(),
                       "dataAlteracaoFinal", request.getDataAlteracaoFinal());
        }
    }

    private void validarPar(String nomeInicial, String inicial, String nomeFinal, String fim) {
        if (isBlank(inicial)) {
            throw new ValidacaoException(nomeInicial + " é obrigatório quando " + nomeFinal + " é informado.");
        }
        if (isBlank(fim)) {
            throw new ValidacaoException(nomeFinal + " é obrigatório quando " + nomeInicial + " é informado.");
        }
        validarFormato(nomeInicial, inicial);
        validarFormato(nomeFinal, fim);

        LocalDateTime dtInicial = parseDate(nomeInicial, inicial);
        LocalDateTime dtFinal = parseDate(nomeFinal, fim);

        if (dtInicial.isAfter(dtFinal)) {
            throw new ValidacaoException(nomeInicial + " não pode ser posterior a " + nomeFinal + ".");
        }
        long dias = ChronoUnit.DAYS.between(dtInicial.toLocalDate(), dtFinal.toLocalDate());
        if (dias > MAX_INTERVAL_DAYS) {
            throw new ValidacaoException(
                    "O intervalo entre " + nomeInicial + " e " + nomeFinal +
                    " deve ser de no máximo " + MAX_INTERVAL_DAYS + " dias.");
        }
    }

    private void validarFormato(String nomeCampo, String valor) {
        if (!DATE_PATTERN.matcher(valor).matches()) {
            throw new ValidacaoException(nomeCampo + " deve estar no formato DD/MM/AAAA.");
        }
        try {
            java.time.LocalDate.parse(valor, DATE_FMT);
        } catch (DateTimeParseException e) {
            throw new ValidacaoException(nomeCampo + " contém uma data inválida: " + valor);
        }
    }

    private LocalDateTime parseDate(String nomeCampo, String valor) {
        try {
            return java.time.LocalDate.parse(valor, DATE_FMT).atStartOfDay();
        } catch (DateTimeParseException e) {
            throw new ValidacaoException(nomeCampo + " contém uma data inválida: " + valor);
        }
    }

    // --- XML Response Parsing ---

    private PesquisarAgendamentoResponse parseResponse(String rawXml) {
        PesquisarAgendamentoResponse response = new PesquisarAgendamentoResponse();
        response.setVagas(new ArrayList<>());
        response.setStatus("ERRO");
        response.setTotalVagas(0);

        if (isBlank(rawXml)) {
            response.setDescricao("Resposta vazia do serviço.");
            return response;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            // Disable external entity processing (XXE prevention)
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(new ByteArrayInputStream(rawXml.getBytes(StandardCharsets.UTF_8)));

            response.setStatus(getTextContent(doc, "status", "ax25"));
            response.setDescricao(getTextContent(doc, "descricao", "ax25"));

            String totalVagasStr = getTextContent(doc, "totalVagas", "ax25");
            if (!isBlank(totalVagasStr)) {
                try {
                    response.setTotalVagas(Integer.parseInt(totalVagasStr.trim()));
                } catch (NumberFormatException ignored) {
                    // keep 0
                }
            }

            NodeList vagaNodes = doc.getElementsByTagNameNS("http://domain.agendamento.prodam.sp.gov.br/xsd", "vaga");
            List<VagaDto> vagas = new ArrayList<>();
            for (int i = 0; i < vagaNodes.getLength(); i++) {
                Element vagaEl = (Element) vagaNodes.item(i);
                VagaDto vaga = parseVaga(vagaEl);
                if (vaga.getCodAgendamento() != null && !vaga.getCodAgendamento().isBlank()) {
                    vagas.add(vaga);
                }
            }
            response.setVagas(vagas);
        } catch (Exception e) {
            log.error("Erro ao parsear resposta SOAP: {}", e.getMessage(), e);
            response.setDescricao("Erro ao processar resposta: " + e.getMessage());
        }

        return response;
    }

    private VagaDto parseVaga(Element el) {
        VagaDto v = new VagaDto();
        v.setCodAgendamento(getChildText(el, "codAgendamento"));
        v.setCnsPaciente(getChildText(el, "cnsPaciente"));
        v.setCodEspecialidade(getChildText(el, "codEspecialidade"));
        v.setCodMotivoCancelamento(getChildText(el, "codMotivoCancelamento"));
        v.setCodProcedimento(getChildText(el, "codProcedimento"));
        v.setDataHoraCancelamento(getChildText(el, "dataHoraCancelamento"));
        v.setDataHoraVaga(getChildText(el, "dataHoraVaga"));
        v.setDataUltimaAlteracao(getChildText(el, "dataUltimaAlteracao"));
        v.setDescricaoProcedimento(getChildText(el, "descricaoProcedimento"));
        v.setEspecialidade(getChildText(el, "especialidade"));
        v.setFlagOcupada(getChildText(el, "flagOcupada"));
        v.setTipoAgenda(getChildText(el, "tipoAgenda"));
        v.setTipoConsulta(getChildText(el, "tipoConsulta"));
        return v;
    }

    private String getTextContent(Document doc, String localName, String prefix) {
        NodeList nodes = doc.getElementsByTagNameNS("http://domain.agendamento.prodam.sp.gov.br/xsd", localName);
        if (nodes.getLength() > 0) {
            return nodes.item(0).getTextContent();
        }
        return null;
    }

    private String getChildText(Element parent, String localName) {
        NodeList nodes = parent.getElementsByTagNameNS("http://domain.agendamento.prodam.sp.gov.br/xsd", localName);
        if (nodes.getLength() > 0) {
            String text = nodes.item(0).getTextContent();
            return text != null && !text.isBlank() ? text.trim() : null;
        }
        return null;
    }

    // --- Persistence ---

    @Transactional
    public void persistirVagas(List<VagaDto> vagas) {
        if (vagas == null || vagas.isEmpty()) return;

        for (VagaDto dto : vagas) {
            AgendamentoVaga entity = vagaRepository.findByCodAgendamento(dto.getCodAgendamento())
                    .orElse(new AgendamentoVaga());

            entity.setCodAgendamento(dto.getCodAgendamento());
            entity.setCnsPaciente(dto.getCnsPaciente());
            entity.setCodEspecialidade(dto.getCodEspecialidade());
            entity.setCodMotivoCancelamento(dto.getCodMotivoCancelamento());
            entity.setCodProcedimento(dto.getCodProcedimento());
            entity.setDescricaoProcedimento(dto.getDescricaoProcedimento());
            entity.setEspecialidade(dto.getEspecialidade());
            entity.setFlagOcupada(dto.getFlagOcupada());
            entity.setTipoAgenda(dto.getTipoAgenda());
            entity.setTipoConsulta(dto.getTipoConsulta());
            entity.setDataHoraVaga(parseDateTime(dto.getDataHoraVaga()));
            entity.setDataUltimaAlteracao(parseDateTime(dto.getDataUltimaAlteracao()));
            entity.setDataHoraCancelamento(parseDateTime(dto.getDataHoraCancelamento()));

            vagaRepository.save(entity);
        }
    }

    private LocalDateTime parseDateTime(String value) {
        if (isBlank(value)) return null;
        try {
            return LocalDateTime.parse(value.trim(), DATETIME_FMT);
        } catch (DateTimeParseException e) {
            log.warn("Não foi possível converter data/hora: {}", value);
            return null;
        }
    }

    private void registrarAuditoria(PesquisarAgendamentoRequest request,
                                    String status, int totalVagas, String descricao) {
        ConsultaAgendamento auditoria = new ConsultaAgendamento();
        auditoria.setCmesExecutante(request.getCmesExecutante());
        auditoria.setCnsProfissional(request.getCnsProfissional());
        auditoria.setDataVagaInicial(request.getDataVagaInicial());
        auditoria.setDataVagaFinal(request.getDataVagaFinal());
        auditoria.setDataAlteracaoInicial(request.getDataAlteracaoInicial());
        auditoria.setDataAlteracaoFinal(request.getDataAlteracaoFinal());
        auditoria.setStatusRetorno(status);
        auditoria.setTotalVagas(totalVagas);
        auditoria.setDescricaoRetorno(descricao != null && descricao.length() > 2000
                ? descricao.substring(0, 2000) : descricao);
        consultaRepository.save(auditoria);
    }

    // --- Helpers ---

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private boolean hasValue(String value) {
        return value != null && !value.isBlank();
    }
}
