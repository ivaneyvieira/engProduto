USE sqldados;

DO @PESQUISA := :pesquisa;
DO @PESQUISA_LIKE := CONCAT('%', :pesquisa, '%');

DROP TEMPORARY TABLE IF EXISTS T_ACERTO;
CREATE TEMPORARY TABLE T_ACERTO
(
  INDEX (numloja, prdno, grade)
)
SELECT M.numero,
       M.numloja,
       M.numloja                                              AS storeno,
       M.data,
       M.hora,
       M.prdno,
       M.grade,
       M.noLogin,
       M.noGravado,
       M.noConfirmacao,
       M.noEntregue,
       M.noRecebido,
       M.observacao,
       M.movimentacao,
       M.estoque,
       M.noRota,
       M.impresso,
       M.localizacao,
       CAST(IF(dataEntrege = 0, NULL, dataEntrege) AS date)   AS dataEntrege,
       SEC_TO_TIME(horaEntrege)                               AS horaEntrege,
       CAST(IF(dataRecebido = 0, NULL, dataRecebido) AS date) AS dataRecebido,
       SEC_TO_TIME(horaRecebido)                              AS horaRecebido
FROM sqldados.produtoMovimentacao AS M
WHERE (numero = :numero OR :numero = -1)
  AND (numloja = :numLoja OR :numLoja = 0)
  AND (data >= :dataInicial OR :dataInicial = 0)
  AND (data <= :dataFinal OR :dataFinal = 0)
  AND (CASE :status
         WHEN 'T' THEN TRUE
         WHEN 'G' THEN IFNULL(M.noGravado, 0) > 0 && IFNULL(M.noEntregue, 0) = 0 && IFNULL(M.noRecebido, 0) = 0
         WHEN 'E' THEN IFNULL(M.noGravado, 0) > 0 && IFNULL(M.noEntregue, 0) > 0 && IFNULL(M.noRecebido, 0) = 0
         WHEN 'R' THEN IFNULL(M.noGravado, 0) > 0 && IFNULL(M.noEntregue, 0) > 0 && IFNULL(M.noRecebido, 0) > 0
                  ELSE FALSE
       END);

DROP TEMPORARY TABLE IF EXISTS T_PRD;
CREATE TEMPORARY TABLE T_PRD
(
  PRIMARY KEY (prdno, grade)
)
SELECT prdno, grade
FROM T_ACERTO
WHERE prdno != ''
GROUP BY prdno, grade;

DROP TEMPORARY TABLE IF EXISTS T_STK;
CREATE TEMPORARY TABLE T_STK
(
  PRIMARY KEY (storeno, prdno, grade)
)
SELECT storeno, prdno AS prdno, grade AS grade, SUM(ROUND((qtty_varejo + qtty_atacado) / 1000)) AS estSis
FROM
  sqldados.stk
    INNER JOIN T_PRD
               USING (prdno, grade)
WHERE storeno IN (2, 3, 4, 5, 8)
  AND (storeno = :numLoja OR :numLoja = 0)
GROUP BY storeno, prdno, grade;

DROP TEMPORARY TABLE IF EXISTS T_KARDEC;
CREATE TEMPORARY TABLE T_KARDEC
(
  PRIMARY KEY (storeno, prdno, grade)
)
SELECT storeno, prdno AS prdno, grade AS grade, SUM(kardec) AS estCD
FROM sqldados.prdAdicional
WHERE storeno IN (2, 3, 4, 5, 8)
  AND (storeno = :numLoja OR :numLoja = 0)
GROUP BY storeno, prdno, grade;

DROP TEMPORARY TABLE IF EXISTS T_LOC_APP;
CREATE TEMPORARY TABLE T_LOC_APP
(
  PRIMARY KEY (storeno, prdno, grade)
)
SELECT P.storeno, P.prdno, P.grade, P.localizacao AS locApp
FROM
  sqldados.prdAdicional AS P
    INNER JOIN T_ACERTO AS A
               ON P.storeno = A.numloja AND P.prdno = A.prdno AND P.grade = A.grade
GROUP BY P.storeno, P.prdno, P.grade;

DROP TEMPORARY TABLE IF EXISTS T_BARCODE;
CREATE TEMPORARY TABLE T_BARCODE
(
  PRIMARY KEY (prdno, grade)
)
SELECT P.no                                                                                                          AS prdno,
       IFNULL(B.grade, '')                                                                                           AS grade,
       MAX(TRIM(IF(B.grade IS NULL, IFNULL(IF(LENGTH(TRIM(P.barcode)) = 13, P.barcode, NULL), P2.gtin),
                   B.barcode)))                                                                                      AS codbar
FROM
  sqldados.prd                AS P
    LEFT JOIN sqldados.prd2   AS P2
              ON P.no = P2.prdno
    LEFT JOIN sqldados.prdbar AS B
              ON P.no = B.prdno AND B.grade != '' AND LENGTH(TRIM(B.barcode)) = 13
WHERE P.no IN ( SELECT DISTINCT prdno FROM T_ACERTO )
GROUP BY P.no, B.grade
HAVING codbar != '';

SELECT numero                   AS numero,
       numloja                  AS numloja,
       S.sname                  AS lojaSigla,
       data                     AS data,
       hora                     AS hora,
       UL.no                    AS noLogin,
       UL.login                 AS login,
       UL.name                  AS usuario,
       A.prdno                  AS prdno,
       TRIM(MID(P.name, 1, 37)) AS descricao,
       A.grade                  AS grade,
       P.mfno                   AS codFor,
       L.locApp                 AS locApp,
       B.codbar                 AS barcode,
       TRIM(P.mfno_ref)         AS ref,
       A.impresso               AS impresso,
       UG.no                    AS noGravado,
       UG.login                 AS gravadoLogin,
       UC.no                    AS noConfirmacao,
       UC.login                 AS confirmacaoLogin,
       EE.no                    AS noEntregue,
       EE.login                 AS entregue,
       EE.name                  AS entregueNome,
       ER.no                    AS noRecebido,
       ER.login                 AS recebido,
       ER.name                  AS recebidoNome,
       A.movimentacao           AS movimentacao,
       A.estoque                AS estoque,
       IFNULL(KD.estCD, 0)      AS estCD,
       IFNULL(STK.estSis, 0)    AS estSis,
       A.noRota                 AS noRota,
       A.localizacao            AS localizacao,
       dataEntrege              AS dataEntrege,
       horaEntrege              AS horaEntrege,
       dataRecebido             AS dataRecebido,
       horaRecebido             AS horaRecebido,
       observacao               AS observacao
FROM
  T_ACERTO                   AS A
    LEFT JOIN T_STK          AS STK
              USING (storeno, prdno, grade)
    LEFT JOIN T_KARDEC       AS KD
              USING (storeno, prdno, grade)
    LEFT JOIN sqldados.users AS UL
              ON UL.no = A.noLogin
    LEFT JOIN sqldados.users AS UG
              ON UG.no = A.noGravado
    LEFT JOIN sqldados.users AS UC
              ON UC.no = A.noConfirmacao
    LEFT JOIN sqldados.users AS EE
              ON EE.no = A.noEntregue
    LEFT JOIN sqldados.users AS ER
              ON ER.no = noRecebido
    LEFT JOIN T_BARCODE      AS B
              ON B.prdno = A.prdno AND B.grade = A.grade
    LEFT JOIN sqldados.store AS S
              ON S.no = A.numloja
    LEFT JOIN sqldados.prd   AS P
              ON P.no = A.prdno
    LEFT JOIN T_LOC_APP      AS L
              ON L.storeno = A.numloja AND L.prdno = A.prdno AND L.grade = A.grade
WHERE numero > 0
  AND TRIM(A.prdno) != ''
  AND (MID(locApp, 1, 4) IN (:listaUser) OR 'TODOS' IN (:listaUser) OR TRIM(IFNULL(locApp, '')) = '')
HAVING (@PESQUISA = '' OR numero LIKE @PESQUISA OR lojaSigla LIKE @PESQUISA OR recebido LIKE @PESQUISA_LIKE OR
        entregue LIKE @PESQUISA_LIKE OR gravadoLogin LIKE @PESQUISA_LIKE OR localizacao LIKE @PESQUISA)