package br.com.astrosoft.produto.model.beans

import br.com.astrosoft.produto.model.saci

class ProdutoCadastro {
  var prdno: String? = null
  var codigo: String? = null
  var descricao: String? = null
  var unidade: String? = null
  var convEnt: String? = null
  var rotulo: String? = null
  var tributacao: String? = null
  var forn: Int? = null
  var abrev: String? = null
  var ncm: String? = null
  var cst: Int? = null
  var tipo: Int? = null
  var clno: Int? = null
  var refForn: String? = null
  var pesoBruto: Double? = null
  var uGar: String? = null
  var tGar: String? = null
  var emb: Double? = null
  var foraLinha: String? = null
  var saldo: Int? = null
  var ctLoja: Int? = null
  var lojas: String? = null
  var validadeDesc: String? = null
  var descricaoCompleta1: String? = null
  var descricaoCompleta2: String? = null
  
  val validadeOk: Boolean
    get() {
      val unidade = uGar ?: ""
      val tgarNum = tGar?.toIntOrNull() ?: 0
      val valDescNum = validadeDesc?.toIntOrNull() ?: 0
      return (unidade == "Mês" && tgarNum == valDescNum && tgarNum > 0) || (unidade == "Ano" && tgarNum == 999 && valDescNum == 0)
    }
  
  val configSt
    get() = if (ctLoja == 0) "N" else "S"
  
  fun updateSt() {
    prdno?.let { pno ->
      saci.updateProdutoSt(pno)
    }
  }
  
  fun updateCadastro() {
    saci.updateProdutoCadastro(this)
  }
  
  fun modifica(infoModifica: InfoModifica): Int {
    when (infoModifica.registro) {
      ERegistroValidade.CADASTRO  -> {
        return if (uGar != "Mês" || infoModifica.tipo != ETipoValidade.ANO || (infoModifica.validade == 999)) {
          saci.modificaValidadeCadastro(this, infoModifica)
          1
        } else 0
      }
      
      ERegistroValidade.DESCRICAO -> {
        saci.modificaValidadeDescricao(this, infoModifica)
        return 1
      }
      
      else -> return 0
    }
  }
  
  companion object {
    fun find(filtro: FiltroProdutoCadastro): List<ProdutoCadastro> {
      return saci.findProdutoCadastro(filtro)
    }
  }
}

data class FiltroProdutoCadastro(
    val pesquisa: String,
    val codigo: String,
    val vendno: Int,
    val taxno: String,
    val typeno: Int,
    val clno: Int,
    val rotulo: String,
    val caracter: ECaracter,
    val letraDup: ELetraDup,
    val validade: EValidade,
    val consumo: EConsumo = EConsumo.TODOS,
)