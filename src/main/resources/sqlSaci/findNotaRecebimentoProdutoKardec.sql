USE sqldados;

SET SQL_MODE = '';

DO @DT := 20150101;

DO @LJ := :loja;

DROP TEMPORARY TABLE IF EXISTS T_LOC;
CREATE TEMPORARY TABLE T_LOC
(
  PRIMARY KEY (prdno, grade)
)
SELECT A.prdno AS prdno, A.grade AS grade, TRIM(MID(A.localizacao, 1, 4)) AS localizacao
FROM sqldados.prdAdicional AS A
WHERE (A.storeno = IF(:loja = 0, 4, :loja))
  AND (A.prdno = :prdno OR :prdno = '')
  AND (A.grade = :grade OR :grade = '');

DROP TEMPORARY TABLE IF EXISTS T_NOTA;
CREATE TEMPORARY TABLE T_NOTA
(
  PRIMARY KEY (invno, prdno, grade)
)
SELECT I.invno,
       I.prdno,
       I.grade,
       N.storeno,
       L.sname                                                                                    AS lojaSigla,
       IFNULL(A.login, '')                                                                        AS login,
       N.date,
       N.issue_date,
       N.nfname,
       N.invse,
       N.vendno,
       N.grossamt,
       N.ordno,
       N.carrno,
       C.name                                                                                     AS transportadora,
       C.cgc                                                                                      AS cnpjTransportadora,
       CAST(IF(C.addr LIKE CONCAT('%', C.number), C.addr,
               CONCAT(C.addr, ' ', C.number)) AS CHAR)                                            AS enderecoTransportadora,
       C.nei                                                                                      AS bairroTransportadora,
       C.city                                                                                     AS cidadeTransportadora,
       C.state                                                                                    AS ufTransportadora,
       N.auxLong2,
       N.weight,
       N.packages,
       SUM(I.qtty / 1000)                                                                         AS qtty,
       A.marcaRecebimento,
       A.validade,
       IF(A.vencimento = 0, NULL, A.vencimento)                                                   AS vencimento,
       I.cfop,
       I.cstIcms                                                                                  AS cst,
       I.s26                                                                                      AS usernoRecebe,
       IA.empTermo                                                                                AS empTermo,
       IA.empEnvio                                                                                AS usuarioEnvio,
       IA.empReceb                                                                                AS usuarioReceb,
       IFNULL(IA.protocolo, 0)                                                                    AS protocolo,
       N.remarks                                                                                  AS observacaoNota,
       CASE
         WHEN N.account IN ('2.01.20', '2.01.21', '4.01.01.04.02', '4.01.01.06.04', '6.03.01.01.01', '6.03.01.01.02')
                                                          THEN 'Recebimento'
         WHEN N.account IN ('2.01.25')                    THEN 'Devolução'
         WHEN N.type = 1                                  THEN 'Transferência'
         WHEN N.cfo = 1949 AND N.remarks LIKE '%RECLASS%' THEN 'Reclassificação'
                                                          ELSE ''
       END                                                                                        AS tipoNota,
       selecionado                                                                                AS selecionado,
       SUM((I.qtty / 1000) * (I.fob4 / 10000)) / SUM(I.qtty / 1000)                               AS valorUnit,
       SUM((I.qtty / 1000) * (I.fob4 / 10000))                                                    AS valorTotal,
       I.discount / 100                                                                           AS valorDesconto,
       I.baseIcms / 100                                                                           AS baseIcms,
       I.icms / 100                                                                               AS valIcms,
       I.ipiAmt / 100                                                                             AS valIPI,
       I.icmsAliq / 100                                                                           AS icms,
       I.ipi / 100                                                                                AS ipi,
       IF(N.bits & POW(2, 10) = 0, 0, I.m6) / 100                                                 AS frete,
       I.l6 / 100                                                                                 AS outDesp,
       I.icmsSubst / 100                                                                          AS icmsSubst,
       I.baseIcmsSubst / 100                                                                      AS baseSubst,
       A.tipoDevolucao,
       A.quantDevolucao,
       IA.volume                                                                                  AS volumeDevolucao,
       IA.peso                                                                                    AS pesoDevolucao,
       IA.carrno                                                                                  AS transpDevolucao,
       CA.name                                                                                    AS transportadoraDevolucao,
       IA.cet                                                                                     AS cteDevolucao,
       CAST(IF(IA.dataDevolucao = 0, NULL, IA.dataDevolucao) AS date)                             AS dataDevolucao,
       IA.situacaoDev                                                                             AS situacaoDev,
       UA.login                                                                                   AS userDevolucao
FROM
  sqldados.iprd                       AS I
    INNER JOIN sqldados.inv           AS N
               USING (invno)
    LEFT JOIN  sqldados.carr          AS C
               ON C.no = N.carrno
    INNER JOIN sqldados.store         AS L
               ON L.no = N.storeno
    LEFT JOIN  sqldados.iprdAdicional AS A
               ON A.invno = I.invno AND A.prdno = I.prdno AND A.grade = I.grade
    LEFT JOIN  sqldados.invAdicional  AS IA
               ON IA.invno = I.invno AND IA.tipoDevolucao = IFNULL(A.tipoDevolucao, 0)
    LEFT JOIN  sqldados.carr          AS CA
               ON CA.no = IA.carrno
    LEFT JOIN  sqldados.users         AS UA
               ON UA.no = IA.userno
WHERE (N.bits & POW(2, 4) = 0)
  AND (N.date >= @DT)
  AND (N.date >= :dataInicial OR :dataInicial = 0)
  AND (N.storeno IN (1, 2, 3, 4, 5, 8))
  AND (N.storeno = :loja OR :loja = 0)
  AND ((N.account IN ('2.01.20', '2.01.21', '4.01.01.04.02', '4.01.01.06.04', '6.03.01.01.01', '6.03.01.01.02')) OR
       (N.account IN ('2.01.25')) OR (N.type = 1) OR (N.cfo = 1949 AND N.remarks LIKE '%RECLASS%'))
  AND N.cfo NOT IN (1556, 2556, 1933, 2933)
  AND I.prdno = :prdno
  AND I.grade = :grade
GROUP BY I.invno, I.prdno, I.grade;

DROP TEMPORARY TABLE IF EXISTS T_QUERY;
CREATE TEMPORARY TABLE T_QUERY
SELECT N.storeno                                                                                            AS loja,
       N.lojaSigla                                                                                          AS lojaSigla,
       N.login                                                                                              AS login,
       DATE(N.date)                                                                                         AS data,
       DATE(N.issue_date)                                                                                   AS emissao,
       N.invno                                                                                              AS ni,
       TRIM(LEADING '0' FROM TRIM(CONCAT(N.nfname, '/', N.invse)))                                          AS nfEntrada,
       C.no                                                                                                 AS custno,
       S.name                                                                                               AS cliente,
       S.cgc                                                                                                AS cnpjCliente,
       CAST(IF(S.addr LIKE CONCAT('%', S.number), S.addr,
               CONCAT(S.addr, ' ', S.number)) AS CHAR)                                                      AS enderecoCliente,
       S.nei                                                                                                AS bairroCliente,
       S.city                                                                                               AS cidadeCliente,
       S.state                                                                                              AS ufCliente,
       N.vendno                                                                                             AS vendno,
       V.name                                                                                               AS fornecedor,
       V.sname                                                                                              AS fornecedorSigla,
       V.cgc                                                                                                AS cnpjFornecedor,
       CAST(IF(V.addr LIKE CONCAT('%', V.number), V.addr,
               CONCAT(V.addr, ' ', V.number)) AS CHAR)                                                      AS enderecoFornecedor,
       V.nei                                                                                                AS bairroFornecedor,
       V.city                                                                                               AS cidadeFornecedor,
       V.state                                                                                              AS ufFornecedor,
       N.grossamt / 100                                                                                     AS valorNF,
       N.ordno                                                                                              AS pedComp,
       N.carrno                                                                                             AS transp,
       N.transportadora,
       N.cnpjTransportadora,
       N.enderecoTransportadora,
       N.bairroTransportadora,
       N.cidadeTransportadora,
       N.ufTransportadora,
       N.auxLong2                                                                                           AS cte,
       N.packages                                                                                           AS volume,
       N.weight                                                                                             AS peso,
  /*Produto*/
       P.no                                                                                                 AS prdno,
       TRIM(P.no)                                                                                           AS codigo,
       NULL                                                                                                 AS barcodeStrList,
       NULL                                                                                                 AS barcodeStrListEntrada,
       TRIM(MID(P.name, 1, 37))                                                                             AS descricao,
       TRIM(MID(P.name, 37, 3))                                                                             AS un,
       N.grade                                                                                              AS grade,
       IFNULL(L.localizacao, '')                                                                            AS localizacao,
       IFNULL(LS.localizacao, '')                                                                           AS localizacaoSaci,
       P.mfno                                                                                               AS vendnoProduto,
       ROUND(N.qtty)                                                                                        AS quant,
       NULL                                                                                                 AS estoque,
       IFNULL(N.marcaRecebimento, 0)                                                                        AS marca,
       P.mfno_ref                                                                                           AS refFabrica,
       N.cfop                                                                                               AS cfop,
       N.cst                                                                                                AS cst,
       @VALID := IF((tipoGarantia = 3 AND garantia = 999) || (tipoGarantia = 2 AND garantia > 0), 'S',
                    'N')                                                                                    AS validadeValida,
       IF(@VALID = 'S', garantia, NULL)                                                                     AS validade,
       CASE tipoGarantia
         WHEN 0 THEN 'Dias'
         WHEN 1 THEN 'Semanas'
         WHEN 2 THEN 'Meses'
         WHEN 3 THEN 'Anos'
                ELSE ''
       END                                                                                                  AS tipoValidade,
       garantia                                                                                             AS tempoValidade,
       vencimento                                                                                           AS vencimento,
       ER.no                                                                                                AS usernoRecebe,
       ER.login                                                                                             AS usuarioRecebe,
       ES.no                                                                                                AS empNoTermo,
       ES.name                                                                                              AS empNomeTermo,
       UE.no                                                                                                AS usernoEnvio,
       UE.login                                                                                             AS loginEnvio,
       UE.name                                                                                              AS nomeEnvio,
       UR.no                                                                                                AS usernoReceb,
       UR.login                                                                                             AS loginReceb,
       IF(N.protocolo = 0, '', LPAD(N.protocolo, 6, '0'))                                                   AS protocolo,
       UR.name                                                                                              AS nomeReceb,
       ES.cpf                                                                                               AS empCpfTermo,
       ES.email                                                                                             AS empEmailTermo,
       observacaoNota                                                                                       AS observacaoNota,
       tipoNota                                                                                             AS tipoNota,
       selecionado                                                                                          AS selecionado,
       NULL                                                                                                 AS dataVenda,
       NULL                                                                                                 AS vendas,
       NULL                                                                                                 AS qtty01,
       NULL                                                                                                 AS venc01,
       NULL                                                                                                 AS qtty02,
       NULL                                                                                                 AS venc02,
       NULL                                                                                                 AS qtty03,
       NULL                                                                                                 AS venc03,
       NULL                                                                                                 AS qtty04,
       NULL                                                                                                 AS venc04,
       N.valorUnit,
       N.valorTotal,
       N.valorDesconto,
       N.baseIcms,
       N.valIcms,
       N.valIPI,
       N.icms,
       N.ipi,
       N.frete,
       N.outDesp,
       N.icmsSubst,
       N.baseSubst,
       IFNULL(tipoDevolucao, 0)                                                                             AS tipoDevolucao,
       IF(IFNULL(tipoDevolucao, 0) = 0, 0, IFNULL(quantDevolucao, 0))                                       AS quantDevolucao,
       volumeDevolucao,
       pesoDevolucao,
       transpDevolucao,
       transportadoraDevolucao,
       cteDevolucao,
       dataDevolucao,
       situacaoDev,
       userDevolucao
FROM
  T_NOTA                       AS N
    LEFT JOIN  sqldados.users  AS ER
               ON ER.no = N.usernoRecebe
    LEFT JOIN  sqldados.emp    AS ES
               ON ES.no = N.empTermo
    LEFT JOIN  sqldados.users  AS UE
               ON UE.no = N.usuarioEnvio
    LEFT JOIN  sqldados.users  AS UR
               ON UR.no = N.usuarioReceb
    LEFT JOIN  sqldados.vend   AS V
               ON V.no = N.vendno
    LEFT JOIN  sqldados.custp  AS C
               ON C.cpf_cgc = V.cgc
    INNER JOIN sqldados.prd    AS P
               ON P.no = N.prdno
    LEFT JOIN  T_LOC           AS L
               ON L.prdno = N.prdno AND L.grade = N.grade
    LEFT JOIN  sqldados.prdloc AS LS
               ON LS.prdno = N.prdno AND LS.grade = N.grade AND LS.storeno = 4
    LEFT JOIN  sqldados.store  AS S
               ON S.no = N.storeno
WHERE (N.prdno = :prdno OR :prdno = '')
  AND (N.grade = :grade OR :grade = '');

SELECT loja,
       lojaSigla,
       login,
       data,
       emissao,
       ni,
       nfEntrada,
       custno,
       cliente,
       cnpjCliente,
       enderecoCliente,
       bairroCliente,
       cidadeCliente,
       ufCliente,
       vendno,
       fornecedor,
       fornecedorSigla,
       cnpjFornecedor,
       enderecoFornecedor,
       bairroFornecedor,
       cidadeFornecedor,
       ufFornecedor,
       valorNF,
       pedComp,
       transp,
       transportadora,
       cnpjTransportadora,
       enderecoTransportadora,
       bairroTransportadora,
       cidadeTransportadora,
       ufTransportadora,
       cte,
       volume,
       peso,
       usernoRecebe,
       usuarioRecebe,
       empNoTermo,
       empNomeTermo,
       usernoEnvio,
       loginEnvio,
       nomeEnvio,
       usernoReceb,
       loginReceb,
       nomeReceb,
       protocolo,
       empCpfTermo,
       empEmailTermo,
  /*Produto*/
       prdno,
       codigo,
       barcodeStrList,
       barcodeStrListEntrada,
       descricao,
       grade,
       vendnoProduto,
       localizacao,
       localizacaoSaci,
       quant,
       estoque,
       marca,
       refFabrica,
       cfop,
       cst,
       un,
       1             AS marcaSelecionada,
       validadeValida,
       validade,
       vencimento,
       tipoValidade,
       tempoValidade,
       observacaoNota,
       tipoNota,
       selecionado,
       dataVenda,
       vendas,
       qtty01,
       venc01,
       qtty02,
       venc02,
       qtty03,
       venc03,
       qtty04,
       venc04,
       valorUnit,
       valorTotal,
       valorDesconto,
       baseIcms,
       valIcms,
       valIPI,
       icms,
       ipi,
       frete,
       outDesp,
       icmsSubst,
       baseSubst,
       tipoDevolucao AS motivoDevolucao,
       quantDevolucao,
       pesoDevolucao,
       volumeDevolucao,
       transpDevolucao,
       transportadoraDevolucao,
       cteDevolucao,
       dataDevolucao,
       situacaoDev,
       userDevolucao,
       NULL          AS notaDevolucao,
       NULL          AS emissaoDevolucao,
       NULL          AS valorDevolucao,
       ''            AS obsDevolucao
FROM T_QUERY AS Q
WHERE (marca = 1)/*Recebido*/

