-- V1__create_tables.sql
-- Schema Oracle para AgendamentoService SIGA Saúde

CREATE TABLE agendamento_vaga (
    id                        NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cod_agendamento           VARCHAR2(50)  NOT NULL,
    cns_paciente              VARCHAR2(15),
    cod_especialidade         VARCHAR2(50),
    cod_motivo_cancelamento   VARCHAR2(50),
    cod_procedimento          VARCHAR2(20),
    data_hora_cancelamento    TIMESTAMP,
    data_hora_vaga            TIMESTAMP,
    data_ultima_alteracao     TIMESTAMP,
    descricao_procedimento    VARCHAR2(500),
    especialidade             VARCHAR2(255),
    flag_ocupada              CHAR(1)       CHECK (flag_ocupada IN ('S','N')),
    tipo_agenda               CHAR(1)       CHECK (tipo_agenda IN ('L','R')),
    tipo_consulta             CHAR(1)       CHECK (tipo_consulta IN ('P','R','T')),
    dt_criacao                TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    dt_atualizacao            TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    CONSTRAINT uq_cod_agendamento UNIQUE (cod_agendamento)
);

CREATE TABLE consulta_agendamento (
    id                        NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    cmes_executante           VARCHAR2(20)  NOT NULL,
    cns_profissional          VARCHAR2(15)  NOT NULL,
    data_vaga_inicial         VARCHAR2(10),
    data_vaga_final           VARCHAR2(10),
    data_alteracao_inicial    VARCHAR2(10),
    data_alteracao_final      VARCHAR2(10),
    dt_consulta               TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
    status_retorno            VARCHAR2(10),
    total_vagas               NUMBER(10)    DEFAULT 0,
    descricao_retorno         VARCHAR2(2000)
);

CREATE INDEX idx_vaga_cns_paciente     ON agendamento_vaga (cns_paciente);
CREATE INDEX idx_vaga_data_hora_vaga   ON agendamento_vaga (data_hora_vaga);
CREATE INDEX idx_consulta_cmes_cns     ON consulta_agendamento (cmes_executante, cns_profissional);
