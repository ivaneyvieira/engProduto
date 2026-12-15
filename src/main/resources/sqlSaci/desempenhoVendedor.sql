USE sqldados;

DROP TEMPORARY TABLE IF EXISTS T_VENDAS;
CREATE TEMPORARY TABLE T_VENDAS
(
  PRIMARY KEY (storeno, empno)
)
SELECT storeno,
       empno,
       COUNT(DISTINCT xano, pdvno, storeno) AS quantVenda,
       SUM((grossamt - discount) / 100)     AS valorVenda
FROM sqldados.nf AS X
WHERE (issuedate >= :dtIncial OR :dtIncial = 0)
  AND (issuedate <= :dtFinal OR :dtFinal = 0)
  AND storeno IN (2, 3, 4, 5, 8)
  AND (storeno = :loja OR :loja = 0)
  AND cfo IN (5102, 5117, 5405, 6102, 6117, 6403, 5922, 6922)
  AND X.status <> 1
GROUP BY storeno, empno;

DROP TEMPORARY TABLE IF EXISTS T_DEV;
CREATE TEMPORARY TABLE T_DEV
(
  PRIMARY KEY (storeno, empno)
)
SELECT storeno, auxShort4 AS empno, COUNT(DISTINCT invno) AS quantDev, SUM(grossamt / 100) AS valorDev
FROM sqldados.inv AS X
WHERE (issue_date >= :dtIncial OR :dtIncial = 0)
  AND (issue_date <= :dtFinal OR :dtFinal = 0)
  AND storeno IN (2, 3, 4, 5, 8)
  AND (storeno = :loja OR :loja = 0)
  AND cfo IN (1202, 1411, 2202, 2411)
  AND X.bits & POW(2, 4) = 0
GROUP BY storeno, auxShort4;

DROP TEMPORARY TABLE IF EXISTS T_CAD;
CREATE TEMPORARY TABLE T_CAD
(
  INDEX (empno)
)
SELECT storeno, salesperson AS empno, COUNT(DISTINCT no) AS quantClientes
FROM sqldados.custp
WHERE (sincedt >= :dtIncial OR :dtIncial = 0)
  AND (sincedt <= :dtFinal OR :dtFinal = 0)
  AND storeno IN (2, 3, 4, 5, 8)
  AND (storeno = :loja OR :loja = 0)
GROUP BY storeno, salesperson;

DROP TEMPORARY TABLE IF EXISTS T_MESTRE;
CREATE TEMPORARY TABLE T_MESTRE
(
  PRIMARY KEY (storeno, empno)
)
SELECT storeno, empno
FROM T_VENDAS
UNION
SELECT storeno, empno
FROM T_DEV
UNION
SELECT storeno, empno
FROM T_CAD;

SELECT M.storeno                AS storeno,
       M.empno                  AS empno,
       E.name                   AS vendedor,
       IFNULL(quantVenda, 0)    AS quantVenda,
       IFNULL(valorVenda, 0.00) AS valorVenda,
       IFNULL(quantClientes, 0) AS quantClientes,
       IFNULL(quantDev, 0)      AS quantDev,
       IFNULL(valorDev, 0.00)   AS valorDev
FROM
  T_MESTRE                 AS M
    LEFT JOIN T_VENDAS     AS V
              USING (storeno, empno)
    LEFT JOIN T_DEV        AS D
              USING (storeno, empno)
    LEFT JOIN T_CAD        AS C
              USING (storeno, empno)
    LEFT JOIN sqldados.emp AS E
              ON E.no = M.empno
WHERE LENGTH(cpf) = 14
ORDER BY storeno, empno
