package br.com.astrosoft.produto.model.planilha

import br.com.astrosoft.framework.model.planilha.Planilha
import br.com.astrosoft.produto.model.beans.NotaVendaRefEntrega

class PlanilhaVendasEntFutEntrega : Planilha<NotaVendaRefEntrega>("Entrega") {
  init {
    columnSheet(NotaVendaRefEntrega::nomeMotorista, header = "Motorista")
    columnSheet(NotaVendaRefEntrega::quantidade, header = "Quant")
    columnSheet(NotaVendaRefEntrega::valorPago, header = "R$ V Pago")
    columnSheet(NotaVendaRefEntrega::valor, header = "Valor")
    columnSheet(NotaVendaRefEntrega::porcentagemValor, header = "% Por Valor")
    columnSheet(NotaVendaRefEntrega::porcentagemQuantidade, header = "% Por Ent")
    columnSheet(NotaVendaRefEntrega::total, header = "R$ Total")
  }
}