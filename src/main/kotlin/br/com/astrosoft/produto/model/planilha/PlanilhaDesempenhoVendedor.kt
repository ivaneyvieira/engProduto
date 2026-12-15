package br.com.astrosoft.produto.model.planilha

import br.com.astrosoft.framework.model.planilha.EAlignment
import br.com.astrosoft.framework.model.planilha.Planilha
import br.com.astrosoft.produto.model.beans.DesempenhoVendedor

class PlanilhaDesempenhoVendedor : Planilha<DesempenhoVendedor>("Vendas") {
  init {
    this.styleHeader = StyleCell(pattern = null, alignmentH = EAlignment.CENTER, wrapText = true)
    columnSheet(DesempenhoVendedor::storeno, header = "Loja", width = 7)
    columnSheet(DesempenhoVendedor::empno, header = "Vendedor", width = 12)
    columnSheet(DesempenhoVendedor::vendedor, header = "Nome do Vendedor")
    columnSheet(DesempenhoVendedor::quantVenda, header = "Quant\nde\nVendas", width = 15)
    columnSheet(DesempenhoVendedor::valorVenda, header = "Valor Total\nde\nVendas", width = 15)
    columnSheet(DesempenhoVendedor::quantClientes, header = "Quant\nCadastro\nClientes", width = 15)
    columnSheet(DesempenhoVendedor::quantDev, header = "Quant\nde\nDevoluções", width = 15)
    columnSheet(DesempenhoVendedor::valorDev, header = "Valor Total\nde\nDevoluções", width = 15)
  }
}