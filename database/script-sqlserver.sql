/* =====================================================================
   SIME-Citizen - Script SQL Server (referência / criação manual)
   A aplicação cria/atualiza as tabelas sozinha (spring.jpa.hibernate.ddl-auto=update).
   Este script serve para documentação ou para criar o schema manualmente.
   ===================================================================== */

IF DB_ID('simecitizen') IS NULL CREATE DATABASE simecitizen;   -- (no Azure SQL o banco já é criado pelo portal/CLI)
GO
USE simecitizen;   -- remova esta linha no Azure SQL
GO

CREATE TABLE regioes (
    id_regiao          BIGINT IDENTITY(1,1) PRIMARY KEY,
    nome               VARCHAR(100)  NOT NULL,
    cidade             VARCHAR(100)  NOT NULL,
    uf                 VARCHAR(2)    NOT NULL,
    nivel_risco        VARCHAR(20)   NOT NULL CHECK (nivel_risco IN ('BAIXO','MEDIO','ALTO','MUITO_ALTO')),
    populacao_estimada INT           NULL,
    area_km2           DECIMAL(10,2) NULL,
    data_cadastro      DATETIME2     NOT NULL
);

CREATE TABLE cidadaos (
    id_cidadao      BIGINT IDENTITY(1,1) PRIMARY KEY,
    nome            VARCHAR(120) NOT NULL,
    email           VARCHAR(150) NOT NULL UNIQUE,
    telefone        VARCHAR(20)  NULL,
    data_nascimento DATE         NULL,
    recebe_alertas  BIT          NOT NULL,
    data_cadastro   DATETIME2    NOT NULL,
    id_regiao       BIGINT       NOT NULL REFERENCES regioes(id_regiao)
);

CREATE TABLE eventos_urbanos (
    id_evento             BIGINT IDENTITY(1,1) PRIMARY KEY,
    tipo                  VARCHAR(30)  NOT NULL,
    descricao             VARCHAR(500) NOT NULL,
    gravidade             INT          NOT NULL CHECK (gravidade BETWEEN 1 AND 5),
    status                VARCHAR(20)  NOT NULL,
    latitude              DECIMAL(9,6) NULL,
    longitude             DECIMAL(9,6) NULL,
    data_ocorrencia       DATETIME2    NOT NULL,
    id_regiao             BIGINT       NOT NULL REFERENCES regioes(id_regiao),
    id_cidadao_reportante BIGINT       NULL     REFERENCES cidadaos(id_cidadao)
);

CREATE TABLE alertas_urbanos (
    id_alerta      BIGINT IDENTITY(1,1) PRIMARY KEY,
    titulo         VARCHAR(120)  NOT NULL,
    mensagem       VARCHAR(1000) NOT NULL,
    nivel          VARCHAR(20)   NOT NULL,
    data_emissao   DATETIME2     NOT NULL,
    data_expiracao DATETIME2     NULL,
    ativo          BIT           NOT NULL,
    id_evento      BIGINT        NOT NULL REFERENCES eventos_urbanos(id_evento)
);
GO

-- Dados de exemplo
INSERT INTO regioes (nome, cidade, uf, nivel_risco, populacao_estimada, area_km2, data_cadastro) VALUES
 ('Jardim Pantanal', 'São Paulo', 'SP', 'MUITO_ALTO', 45000, 3.75, SYSDATETIME()),
 ('Vila Prudente',   'São Paulo', 'SP', 'MEDIO',      104000, 9.90, SYSDATETIME());

INSERT INTO cidadaos (nome, email, telefone, data_nascimento, recebe_alertas, data_cadastro, id_regiao) VALUES
 ('Maria Souza', 'maria.souza@email.com', '(11) 98888-7777', '1995-04-12', 1, SYSDATETIME(), 1),
 ('João Lima',   'joao.lima@email.com',   '(11) 97777-6666', '1988-09-30', 1, SYSDATETIME(), 2);

INSERT INTO eventos_urbanos (tipo, descricao, gravidade, status, latitude, longitude, data_ocorrencia, id_regiao, id_cidadao_reportante) VALUES
 ('ALAGAMENTO', 'Rua Erva do Sereno alagada, água na altura do joelho', 4, 'ABERTO', -23.497500, -46.436100, SYSDATETIME(), 1, 1);

INSERT INTO alertas_urbanos (titulo, mensagem, nivel, data_emissao, data_expiracao, ativo, id_evento) VALUES
 ('Alagamento no Jardim Pantanal', 'Evite a região e procure locais altos. Não atravesse áreas alagadas.', 'ALERTA', SYSDATETIME(), DATEADD(HOUR, 12, SYSDATETIME()), 1, 1);
GO
