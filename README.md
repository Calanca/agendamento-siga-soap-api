# Agendamento Service

API Spring Boot para consultar vagas de agendamento no WebService SOAP da SIGA Saude (PRODAM), aplicar validacoes de negocio e persistir os dados no Oracle.

## Status Atual

1. Sem acesso real ao ambiente de homologacao (HSIGA) no momento.
2. Testes funcionais locais realizados com perfil `local` usando banco H2 em memoria.
3. Integracao SOAP real permanece pendente de credenciais/rede de homologacao.

## Objetivo

1. Consumir o metodo pesquisarAgendamento do SOAP AgendamentoService.
2. Persistir vagas com estrategia de upsert por codigo de agendamento.
3. Registrar auditoria de cada consulta.
4. Expor endpoints REST para consulta e listagem dos dados persistidos.

## Stack

1. Java 21
2. Spring Boot 3.3.5
3. Spring Web e Spring Web Services
4. Spring Data JPA
5. Flyway
6. Oracle JDBC
7. Maven

## Estrutura Principal

1. [src/main/java/br/gov/prodam/siga/agendamento/controller/AgendamentoController.java](src/main/java/br/gov/prodam/siga/agendamento/controller/AgendamentoController.java)
2. [src/main/java/br/gov/prodam/siga/agendamento/service/AgendamentoService.java](src/main/java/br/gov/prodam/siga/agendamento/service/AgendamentoService.java)
3. [src/main/java/br/gov/prodam/siga/agendamento/client/AgendamentoSoapClient.java](src/main/java/br/gov/prodam/siga/agendamento/client/AgendamentoSoapClient.java)
4. [src/main/java/br/gov/prodam/siga/agendamento/config/AgendamentoSoapConfig.java](src/main/java/br/gov/prodam/siga/agendamento/config/AgendamentoSoapConfig.java)
5. [src/main/resources/application.properties](src/main/resources/application.properties)
6. [src/main/resources/application-hsiga.properties](src/main/resources/application-hsiga.properties)
7. [src/main/resources/application-producao.properties](src/main/resources/application-producao.properties)
8. [src/main/resources/db/migration/V1__create_tables.sql](src/main/resources/db/migration/V1__create_tables.sql)
9. [src/main/resources/wsdl/AgendamentoService.wsdl](src/main/resources/wsdl/AgendamentoService.wsdl)

## Perfis e Configuracao

A aplicacao usa perfis por ambiente e le segredos por variavel de ambiente.

1. Perfil default: hsiga
2. Perfil local: local (H2 em memoria, sem Oracle)
3. Perfil producao: producao

Arquivo base:

1. [src/main/resources/application.properties](src/main/resources/application.properties)

Arquivos por ambiente:

1. [src/main/resources/application-hsiga.properties](src/main/resources/application-hsiga.properties)
2. [src/main/resources/application-local.properties](src/main/resources/application-local.properties)
3. [src/main/resources/application-producao.properties](src/main/resources/application-producao.properties)

## Variaveis de Ambiente Obrigatorias

1. SPRING_PROFILES_ACTIVE
2. ORACLE_URL
3. ORACLE_USER
4. ORACLE_PASSWORD
5. SIGA_SOAP_URL
6. SIGA_SOAP_LOGIN
7. SIGA_SOAP_PASSWORD
8. SIGA_SOAP_SISTEMA

Modelo local:

1. [.env.example](.env.example)

Observacao:

1. A aplicacao nao carrega arquivo .env automaticamente.
2. Em execucao real, exporte variaveis no ambiente, pipeline CI/CD ou gerenciador de segredos.

## Executando Localmente

1. Defina as variaveis de ambiente no PowerShell (modo local):

    $env:SPRING_PROFILES_ACTIVE="local"
    $env:SIGA_SOAP_URL="http://hws.siga.saude.prefeitura.sp.gov.br:8080/smsservices/services/AgendamentoService"
    $env:SIGA_SOAP_LOGIN="seu_login"
    $env:SIGA_SOAP_PASSWORD="sua_senha"
    $env:SIGA_SOAP_SISTEMA="seu_sistema"

2. Para validar perfil hsiga/producao, alem das variaveis SOAP, configure tambem:

    $env:ORACLE_URL="jdbc:oracle:thin:@//host:1521/service_name"
    $env:ORACLE_USER="usuario_oracle"
    $env:ORACLE_PASSWORD="senha_oracle"

3. Compile e execute:

    mvn clean spring-boot:run

4. Execute testes:

    mvn test

## Build e Geracao de Stubs SOAP

O plugin jaxws-maven-plugin executa wsimport com base no WSDL local e gera fontes em target/generated-sources/wsimport durante o build.

Configuracao no pom:

1. [pom.xml](pom.xml)

## Regras de Validacao

Implementadas em [src/main/java/br/gov/prodam/siga/agendamento/service/AgendamentoService.java](src/main/java/br/gov/prodam/siga/agendamento/service/AgendamentoService.java).

1. cmesExecutante obrigatorio.
2. cnsProfissional obrigatorio e com 15 digitos.
3. Deve existir pelo menos um par de datas completo:
4. dataVagaInicial + dataVagaFinal, ou
5. dataAlteracaoInicial + dataAlteracaoFinal.
6. Formato obrigatorio DD/MM/AAAA.
7. Intervalo maximo de 15 dias no par informado.

## Persistencia

Migration Oracle:

1. [src/main/resources/db/migration/V1__create_tables.sql](src/main/resources/db/migration/V1__create_tables.sql)

Tabelas:

1. agendamento_vaga
2. consulta_agendamento

Comportamento:

1. Upsert por cod_agendamento para evitar duplicidade.
2. Auditoria da consulta com status, total de vagas e descricao de retorno.

## Endpoints REST

Controlador:

1. [src/main/java/br/gov/prodam/siga/agendamento/controller/AgendamentoController.java](src/main/java/br/gov/prodam/siga/agendamento/controller/AgendamentoController.java)

1. POST /api/agendamentos/consultar
2. GET /api/agendamentos
3. GET /api/agendamentos/{codAgendamento}

Exemplo de payload para POST /api/agendamentos/consultar:

    {
      "cmesExecutante": "2787768",
      "cnsProfissional": "980016286972973",
      "dataVagaInicial": "01/01/2026",
      "dataVagaFinal": "10/01/2026"
    }

Exemplo de resposta de erro de validacao:

    {
      "timestamp": "2026-04-07T17:00:00",
      "status": 400,
      "error": "Bad Request",
      "message": "cnsProfissional deve ter 15 digitos."
    }

## Tratamento de Erros

Handler global:

1. [src/main/java/br/gov/prodam/siga/agendamento/exception/GlobalExceptionHandler.java](src/main/java/br/gov/prodam/siga/agendamento/exception/GlobalExceptionHandler.java)

Mapeamentos principais:

1. ValidacaoException -> 400
2. SoapIntegracaoException -> 502
3. Exception generica -> 500

## Testes

1. [src/test/java/br/gov/prodam/siga/agendamento/service/AgendamentoValidacaoTest.java](src/test/java/br/gov/prodam/siga/agendamento/service/AgendamentoValidacaoTest.java)
2. [src/test/java/br/gov/prodam/siga/agendamento/service/AgendamentoServiceTest.java](src/test/java/br/gov/prodam/siga/agendamento/service/AgendamentoServiceTest.java)

## Seguranca e Boas Praticas

1. Nao commitar credenciais reais.
2. Use variaveis de ambiente, secret manager ou vault.
3. Mantenha logs de SOAP em INFO ou WARN em producao.
4. Adicione autenticacao na API REST antes de exposicao externa.
