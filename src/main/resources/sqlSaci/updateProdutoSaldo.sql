USE sqldados;

DROP TEMPORARY TABLE IF EXISTS T_GRADE;
CREATE TEMPORARY TABLE T_GRADE
(
  PRIMARY KEY (prdno, grade)
)
SELECT P.no AS prdno, gradeno, val AS grade, V.bits & POW(2, 0) AS inativo
FROM
  sqldados.grdval             AS V
    INNER JOIN sqldados.grade AS G
               ON G.no = V.gradeno
    INNER JOIN sqldados.prd   AS P
               ON G.no = TRIM(MID(P.grade_l, 1, 10)) * 1
WHERE P.no = :prdno
  AND V.val = :grade
GROUP BY P.no, V.val;

UPDATE sqldados.grdval AS V INNER JOIN T_GRADE AS G ON V.gradeno = G.gradeno AND V.val = G.grade
SET V.bits = IF(:gradeInativa, V.bits | POW(2, 0), V.bits & (~POW(2, 0)))
WHERE V.bits != IF(:gradeInativa, V.bits | POW(2, 0), V.bits & (~POW(2, 0)))