package br.gov.prodam.siga.agendamento.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_GATEWAY)
public class SoapIntegracaoException extends RuntimeException {

    public SoapIntegracaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
