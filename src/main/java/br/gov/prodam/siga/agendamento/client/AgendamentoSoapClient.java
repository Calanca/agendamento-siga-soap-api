package br.gov.prodam.siga.agendamento.client;

import javax.xml.namespace.QName;
import javax.xml.transform.TransformerException;

import org.springframework.ws.client.core.WebServiceMessageCallback;
import org.springframework.ws.client.core.support.WebServiceGatewaySupport;
import org.springframework.ws.soap.SoapHeader;
import org.springframework.ws.soap.SoapMessage;

/**
 * SOAP 1.2 client for AgendamentoService (SIGA Saúde).
 * <p>
 * Uses raw XML marshalling because wsimport-generated stubs are resolved at build time.
 * Authentication is injected via SOAP headers per the WSDL specification.
 */
public class AgendamentoSoapClient extends WebServiceGatewaySupport {

    private static final String AUTH_NS = "http://auth.smssp.atech.br";
    private static final String SERVICE_NS = "http://service.agendamento.prodam.sp.gov.br";
    private static final String DOMAIN_NS = "http://domain.smssp.fundacao.br/xsd";

    private String login;
    private String password;
    private String sistema;

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setSistema(String sistema) {
        this.sistema = sistema;
    }

    /**
     * Calls pesquisarAgendamento on the remote SOAP service and returns the raw response object.
     *
     * @param cmesExecutante     required CMES code
     * @param cnsProfissional    required CNS of the professional
     * @param dataVagaInicial    slot start date DD/MM/AAAA (may be null if alteration dates provided)
     * @param dataVagaFinal      slot end date DD/MM/AAAA (may be null if alteration dates provided)
     * @param dataAlteracaoInicial alteration start date DD/MM/AAAA (may be null)
     * @param dataAlteracaoFinal   alteration end date DD/MM/AAAA (may be null)
     * @return raw JAXB response from the WS
     */
    public Object pesquisarAgendamento(
            String cmesExecutante,
            String cnsProfissional,
            String dataVagaInicial,
            String dataVagaFinal,
            String dataAlteracaoInicial,
            String dataAlteracaoFinal) {

        String requestXml = buildRequestXml(
                cmesExecutante, cnsProfissional,
                dataVagaInicial, dataVagaFinal,
                dataAlteracaoInicial, dataAlteracaoFinal);

        return getWebServiceTemplate().sendSourceAndReceive(
                new javax.xml.transform.stream.StreamSource(
                        new java.io.StringReader(requestXml)),
                buildAuthCallback(),
                source -> {
                    try {
                        javax.xml.transform.TransformerFactory tf = javax.xml.transform.TransformerFactory.newInstance();
                        javax.xml.transform.Transformer t = tf.newTransformer();
                        java.io.StringWriter sw = new java.io.StringWriter();
                        t.transform(source, new javax.xml.transform.stream.StreamResult(sw));
                        return sw.toString();
                    } catch (javax.xml.transform.TransformerConfigurationException e) {
                        throw new TransformerException(e);
                    }
                });
    }

    private WebServiceMessageCallback buildAuthCallback() {
        return message -> {
            SoapMessage soapMessage = (SoapMessage) message;
            SoapHeader header = soapMessage.getSoapHeader();

            addHeaderElement(header, "login", login);
            addHeaderElement(header, "password", password);
            addHeaderElement(header, "sistema", sistema);
        };
    }

    private void addHeaderElement(SoapHeader header, String localName, String value) {
        QName qname = new QName(AUTH_NS, localName, "ns");
        header.addHeaderElement(qname).setText(value != null ? value : "");
    }

    private String buildRequestXml(
            String cmesExecutante,
            String cnsProfissional,
            String dataVagaInicial,
            String dataVagaFinal,
            String dataAlteracaoInicial,
            String dataAlteracaoFinal) {

        return "<ser:pesquisarAgendamento xmlns:ser=\"" + SERVICE_NS + "\" xmlns:xsd=\"" + DOMAIN_NS + "\">" +
                "<ser:dadosAgendamento>" +
                "<xsd:cmesExecutante>" + escapeXml(cmesExecutante) + "</xsd:cmesExecutante>" +
                "<xsd:cnsProfissional>" + escapeXml(cnsProfissional) + "</xsd:cnsProfissional>" +
                "<xsd:dataVagaInicial>" + escapeXml(nvl(dataVagaInicial)) + "</xsd:dataVagaInicial>" +
                "<xsd:dataVagaFinal>" + escapeXml(nvl(dataVagaFinal)) + "</xsd:dataVagaFinal>" +
                "<xsd:dataAlteracaoInicial>" + escapeXml(nvl(dataAlteracaoInicial)) + "</xsd:dataAlteracaoInicial>" +
                "<xsd:dataAlteracaoFinal>" + escapeXml(nvl(dataAlteracaoFinal)) + "</xsd:dataAlteracaoFinal>" +
                "</ser:dadosAgendamento>" +
                "</ser:pesquisarAgendamento>";
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }

    private String escapeXml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
