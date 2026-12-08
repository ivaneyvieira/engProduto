package br.com.astrosoft.produto.model.beans

data class NotaVendaRefEntrega(val noMotorista: Int, val nomeMotorista: String, val quantidade: Int, val valor: Double)

fun List<NotaVendaRef>.entregas(): List<NotaVendaRefEntrega> {
  return this.groupBy { it.noMotorista }.mapNotNull {
    val noMotorista = it.key ?: return@mapNotNull null
    val nomeMotorista = it.value.firstOrNull()?.nomeMotorista ?: return@mapNotNull null
    val quantidade = it.value.distinctBy { it.nota }.size
    val valor = it.value.sumOf { it.valor ?: 0.00 }
    NotaVendaRefEntrega(
      noMotorista = noMotorista,
      nomeMotorista = nomeMotorista,
      quantidade = quantidade,
      valor = valor
    )
  }
}