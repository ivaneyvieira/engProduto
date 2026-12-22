package br.com.astrosoft.produto.model.beans

import br.com.astrosoft.produto.model.saci

class ProdutoSaldo(
    var loja: Int?,
    var prdno: String?,
    var codigo: Int?,
    var descricao: String?,
    var gradeProduto: String?,
    var unidade: String?,
    var tipoValidade: String?,
    var mesesGarantia: Int?,
    var estoqueLojas: Int?,
    var estoqueLojasVarejo: Int?,
    var estoqueLojasAtacado: Int?,
    var qttyVarejo: Int?,
    var qttyAtacado: Int?,
    var qttyTotal: Int?,
    var custoAtacado: Double?,
    var custoLojasAtacado: Double?,
    var tributacao: String?,
    var rotulo: String?,
    var ncm: String?,
    var fornecedor: Int?,
    var abrev: String?,
    var tipo: Int?,
    var cl: Int?,
    var localizacao: String?,
    var prdnoRel: String?,
    var codigoRel: Int?,
    var gradeInativa: Boolean?,
) {
  val codigoStr
    get() = this.codigo?.toString() ?: ""
  
  val gradeAtiva
    get() = (gradeInativa == false)
  
  fun salva() {
    saci.updateProdutoSaldo(this)
  }
  
  companion object {
    suspend fun findProdutoSaldo(filtro: FiltroProdutoSaldo): List<ProdutoSaldo> {
      return saci.findProdutoSaldo(filtro)
    }
  }
}

data class FiltroProdutoSaldo(
    val loja: Int,
    val temLoja: Boolean = true,
    val comGrade: Boolean = false,
    val pesquisa: String,
    val produto: String,
    val fornecedor: Int,
    val tributacao: String,
    val rotulo: String,
    val tipo: Int,
    val cl: Int,
    val caracter: ECaracter,
    val caracterGrade: ECaracterGrade = ECaracterGrade.TODOS,
    val letraDup: ELetraDup,
    val grade: Boolean,
    val tipoSaldo: ETipoSaldo,
    val estoque: EEstoque,
    val saldo: Int,
    val consumo: EConsumo,
    val update: Boolean,
    val tipoGrade: ETipoGrade = ETipoGrade.T,
) {
  fun lojaSigla(): String {
    return saci.allLojas().firstOrNull { it.no == loja }?.sname ?: ""
  }
}

enum class ECaracter(val value: String, val descricao: String) {
  SIM("S", "Sim"),
  NAO("N", "Não"),
  TODOS("T", "Todos"),
}

enum class ECaracterGrade(val value: String, val descricao: String) {
  SIM("S", "Sim"),
  NAO("N", "Não"),
  TODOS("T", "Todos"),
}

enum class EConsumo(val value: String, val descricao: String) {
  SIM("S", "Sim"),
  NAO("N", "Não"),
  TODOS("T", "Todos"),
}

enum class ELetraDup(val value: String, val descricao: String) {
  SIM("S", "Sim"),
  NAO("N", "Não"),
  TODOS("T", "Todos"),
}

enum class EValidade(val descricao: String) {
  Valida("Válida"),
  Invalida("Inválida"),
  Todas("Todas")
}

enum class EEstoque(val valueEEstoque: String, val descricao: String) {
  MENOR("<", "<"),
  MAIOR(">", ">"),
  IGUAL("=", "="),
  DIFERENTE("#", "≠"),
  TODOS("T", "Todos"),
  ENTRE("E", "Entre"),
}

enum class EValor(val value: String, val descricao: String) {
  MENOR("<", "<"),
  MAIOR(">", ">"),
  IGUAL("=", "="),
  TODOS("T", "Todos"),
}

enum class EDataInicial(val value: String, val descricao: String) {
  ANTES("A", "Antes"),
  DEPOIS("D", "Depois"),
  IGUAL("I", "Igual"),
  VAZIO("V", "Vazio"),
  TODOS("T", "Todos"),
}

enum class ETipoSaldo(val descricao: String) {
  VAREJO("Varejo"),
  ATACADO("Atacado"),
  TOTAL("Total")
}

enum class ETipoGrade(val descricao: String) {
  A("Ativa"),
  I("Inativa"),
  T("Todas")
}

enum class ETipoValidade(val num: Int, val descricao: String) {
  DIA(0, "Dia"),
  SEMANA(1, "Semana"),
  MES(2, "Mês"),
  ANO(3, "Ano"),
  TODOS(4, "Todos");
}

enum class ERegistroValidade(val descricao: String) {
  CADASTRO("No Cadastro"),
  DESCRICAO("Na Descrição")
}

data class InfoModifica(
    val tipo: ETipoValidade?, val validade: Int, val registro: ERegistroValidade?,
)
