package br.com.astrosoft.produto.model.planilha

import br.com.astrosoft.framework.model.planilha.Planilha
import br.com.astrosoft.produto.model.beans.NotaVendaRef

class PlanilhaVendasEntFut : Planilha<NotaVendaRef>("Vendas") {
  init {
    columnSheet(NotaVendaRef::item, header = "Item")
    columnSheet(NotaVendaRef::pedido, header = "Pedido")
    columnSheet(NotaVendaRef::dataPedido, header = "Data")
    columnSheet(NotaVendaRef::area, header = "Rota")
    columnSheet(NotaVendaRef::nota, header = "NF Fat")
    columnSheet(NotaVendaRef::data, header = "Data")
    columnSheet(NotaVendaRef::nfEntrega, header = "NF Ent")
    columnSheet(NotaVendaRef::dataEntrega, header = "Data")
    columnSheet(NotaVendaRef::nomeSeparacao, header = "Separador")
    columnSheet(NotaVendaRef::dataImpressao, header = "Data")
    columnSheet(NotaVendaRef::valor, header = "Valor")
    columnSheet(NotaVendaRef::vendedor, header = "Vendedor")
    columnSheet(NotaVendaRef::nomeMotorista, header = "Motorista")
  }
}