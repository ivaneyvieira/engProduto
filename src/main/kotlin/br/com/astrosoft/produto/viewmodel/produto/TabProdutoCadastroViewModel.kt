package br.com.astrosoft.produto.viewmodel.produto

import br.com.astrosoft.framework.viewmodel.ITabView
import br.com.astrosoft.framework.viewmodel.fail
import br.com.astrosoft.produto.model.beans.*

class TabProdutoCadastroViewModel(val viewModel: ProdutoViewModel) {
  fun findLoja(storeno: Int): Loja? {
    val lojas = Loja.allLojas()
    return lojas.firstOrNull { it.no == storeno }
  }
  
  fun findAllLojas(): List<Loja> {
    return Loja.allLojas()
  }
  
  fun updateView() = viewModel.exec { //subView.execThread {
    val filtro = subView.filtro()
    val produtos = ProdutoCadastro.find(filtro).filter {
      when (filtro.validade) {
        EValidade.Todas    -> true
        EValidade.Valida   -> it.validadeOk
        EValidade.Invalida -> it.validadeOk.not()
      }
    }
    
    subView.updateProdutos(produtos)
  }
  
  fun configProdutosSelecionados() = viewModel.exec {
    val produtos = subView.produtosSelecionados()
    if (produtos.isEmpty()) {
      fail("Nenhum produto selecionado")
    }
    val prdConf = produtos.any { (it.ctLoja ?: 0) > 0 }
    if (prdConf) {
      viewModel.view.showQuestion("Deseja reconfigurar os produtos selecionados?") {
        produtos.forEach { it.updateSt() }
        updateView()
      }
    } else {
      produtos.forEach { it.updateSt() }
      updateView()
    }
  }
  
  fun updatePrecificacao(bean: ProdutoCadastro) = viewModel.exec {
    val itensSelecionados = subView.produtosSelecionados()
    if (itensSelecionados.isEmpty()) {
      fail("Nenhum produto selecionado")
    }
    
    itensSelecionados.forEach { item ->
      bean.prdno = item.prdno
      bean.updateCadastro()
    }
    
    updateView()
  }
  
  fun rotulos(): List<String> {
    return Rotulo.findAll().mapNotNull { it.rotulo }
  }
  
  fun modificaValidade() {
    val seleciona = subView.produtosSelecionados()
    if (seleciona.isEmpty()) fail("Nenhum item selecionado")
    else {
      seleciona.forEach {
        it.modifica(subView.infoModifica())
      }
      updateView()
    }
  }
  
  val subView
    get() = viewModel.view.tabProdutoCadastro
}

interface ITabProdutoCadastro : ITabView {
  fun filtro(): FiltroProdutoCadastro
  fun updateProdutos(produtos: List<ProdutoCadastro>)
  fun produtosSelecionados(): List<ProdutoCadastro>
  fun infoModifica(): InfoModifica
}