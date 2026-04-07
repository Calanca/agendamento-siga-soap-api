package br.gov.prodam.siga.agendamento.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ws.transport.http.HttpComponentsMessageSender;

import br.gov.prodam.siga.agendamento.client.AgendamentoSoapClient;

@Configuration
public class AgendamentoSoapConfig {

    @Value("${siga.soap.url}")
    private String soapUrl;

    @Value("${siga.soap.login}")
    private String soapLogin;

    @Value("${siga.soap.password}")
    private String soapPassword;

    @Value("${siga.soap.sistema}")
    private String soapSistema;

    @Value("${siga.soap.connection-timeout-ms:30000}")
    private int connectionTimeoutMs;

    @Value("${siga.soap.read-timeout-ms:60000}")
    private int readTimeoutMs;

    @Bean
    public AgendamentoSoapClient agendamentoSoapClient() {
        AgendamentoSoapClient client = new AgendamentoSoapClient();
        client.setDefaultUri(soapUrl);
        client.setLogin(soapLogin);
        client.setPassword(soapPassword);
        client.setSistema(soapSistema);
        client.setMessageSender(httpMessageSender());
        return client;
    }

    @Bean
    public HttpComponentsMessageSender httpMessageSender() {
        HttpComponentsMessageSender sender = new HttpComponentsMessageSender();
        sender.setConnectionTimeout(connectionTimeoutMs);
        sender.setReadTimeout(readTimeoutMs);
        return sender;
    }
}
