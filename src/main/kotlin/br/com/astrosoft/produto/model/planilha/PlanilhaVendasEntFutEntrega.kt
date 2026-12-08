package br.com.astrosoft.produto.model.planilha

import br.com.astrosoft.framework.model.planilha.Planilha
import br.com.astrosoft.produto.model.beans.NotaVendaRefEntrega

class PlanilhaVendasEntFutEntrega : Planilha<NotaVendaRefEntrega>("Entrega") {
  init {
    columnSheet(NotaVendaRefEntrega::nomeMotorista, header = "Motorista")
    columnSheet(NotaVendaRefEntrega::quantidade, header = "Quant")
    columnSheet(NotaVendaRefEntrega::valor, header = "Valor")
  }
}