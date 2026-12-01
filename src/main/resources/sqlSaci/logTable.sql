CREATE DATABASE engEstoque;

DROP TABLE IF EXISTS engEstoque.logsql;
CREATE TABLE engEstoque.logsql
(
  id            int(10)     NOT NULL AUTO_INCREMENT,
  appName       varchar(20) NOT NULL,
  dataHora      datetime DEFAULT CURRENT_TIMESTAMP,
  tipo          varchar(20) NOT NULL,
  sqlStatements text,
  tempo         Decimal(10, 4),
  PRIMARY KEY (id),
  INDEX (appName)
)