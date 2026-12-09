package br.com.astrosoft.produto.model.planilha

import br.com.astrosoft.framework.model.planilha.EAlignment
import br.com.astrosoft.framework.model.planilha.Planilha
import br.com.astrosoft.produto.model.beans.NotaVendaRefEntrega

class PlanilhaVendasEntFutEntrega : Planilha<NotaVendaRefEntrega>("Entrega") {
  init {
    this.styleHeader = StyleCell(pattern = null, alignmentH = EAlignment.CENTER, wrapText = true)
    columnSheet(NotaVendaRefEntrega::nomeMotorista, header = "Motorista dos\nMotoristas")
    columnSheet(NotaVendaRefEntrega::valorPago, header = "Valor Pago\ndo Bônus", hasTotal = true)
    columnSheet(NotaVendaRefEntrega::quantidade, header = "Quant\nEntregue", hasTotal = true)
    columnSheet(NotaVendaRefEntrega::valor, header = "Valor\nEntregue", hasTotal = true)
    columnSheet(NotaVendaRefEntrega::porcentagemValor, header = "Bônus por\nValor\nEntregue", hasTotal = true)
    columnSheet(NotaVendaRefEntrega::porcentagemQuantidade, header = "Bônus por\nQuant\nEntregue", hasTotal = true)
    columnSheet(NotaVendaRefEntrega::total, header = "Total\nCalculado do\nBônus", width = 15, hasTotal = true)
  }
}