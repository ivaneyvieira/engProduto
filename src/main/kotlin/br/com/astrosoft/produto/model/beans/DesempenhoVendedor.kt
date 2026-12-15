package br.com.astrosoft.produto.model.beans

import br.com.astrosoft.produto.model.saci
import java.time.LocalDate

class DesempenhoVendedor {
  var storeno: Int? = null
  var empno: Int? = null
  var vendedor: String? = null
  var quantVenda: Int? = null
  var valorVenda: Double? = null
  var quantClientes: Int? = null
  var quantDev: Int? = null
  var valorDev: Double? = null
  
  companion object {
    fun findAll(filtro: FiltroDesempenhoVendedor): List<DesempenhoVendedor> {
      return saci.findDesempenhoVendedor(filtro)
    }
  }
}

data class FiltroDesempenhoVendedor(
    val loja: Int, val dataInicial: LocalDate?, val dataFinal: LocalDate?,
)